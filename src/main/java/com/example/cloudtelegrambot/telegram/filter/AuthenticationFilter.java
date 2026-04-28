package com.example.cloudtelegrambot.telegram.filter;

import com.example.cloudtelegrambot.core.utils.AppUtils;
import com.example.cloudtelegrambot.entity.user.*;
import com.example.cloudtelegrambot.service.user.UserService;
import com.example.cloudtelegrambot.telegram.TelegramBot;
import com.example.cloudtelegrambot.telegram.handler.UpdateHandler;
import com.example.cloudtelegrambot.telegram.service.MessageService;
import com.example.cloudtelegrambot.telegram.service.TextService;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
public class AuthenticationFilter {
    private static final Logger _logger = LoggerFactory.getLogger(AuthenticationFilter.class);
    private static final String USERNAME_REGEX = "^[a-zA-Z][a-zA-Z0-9_]{4,31}$";
    private final UserService userService;
    private final AppUtils appUtils;
    private final TelegramBot telegramBot;
    private final ApplicationContext applicationContext;
    private final TextService textService;
    private final MessageService messageService;

    @Autowired
    public AuthenticationFilter(UserService userService, TextService textService, AppUtils appUtils, TelegramBot telegramBot, ApplicationContext applicationContext, MessageService messageService) {
        this.userService = userService;
        this.textService = textService;
        this.appUtils = appUtils;
        this.telegramBot = telegramBot;
        this.applicationContext = applicationContext;
        this.messageService = messageService;
    }


    public void handler(Update update) {
        if (update.hasMessage() || update.hasCallbackQuery()) {
            User telegramUser = update.hasMessage() ? update.getMessage().getFrom() : update.getCallbackQuery().getFrom();
            Long chatId = update.hasMessage() ? update.getMessage().getChatId() : update.getCallbackQuery().getMessage().getChatId();
            String text = update.getMessage() != null ? update.getMessage().getText() : null;

            _logger.info("CHAT-ID: {}, TEXT: {}", chatId, text);

            Optional<UserEntity> optionalUser = userService.getOne(chatId);

            if (optionalUser.isPresent()) {
                UserEntity user = optionalUser.get();

                user.setUserType(telegramUser.getIsPremium() != null ? (telegramUser.getIsPremium() ? UserType.PREMIUM : UserType.SIMPLE) : UserType.SIMPLE);

                if (user.getStatus() == UserStatus.DELETED) {
                    user.setStatus(UserStatus.ACTIVE);
                    userService.update(user);
                }

                if (user.getStatus() == UserStatus.BLOCKED) {
                    user.setStatus(UserStatus.ACTIVE);
                    userService.update(user);
                }

                if (!user.is_register() && user.getUsername() == null) {
                    if (text == null) {
                        messageService.sendMessage(chatId, "✍️ Iltimos, username kiriting:");
                        return;
                    }
                    if (userService.existsByUsername(text.toLowerCase())) {
                        messageService.sendMessage(user.getId(),
                                """
                                        ❌Kechirasiz, bu foydalanuvchi nomi band.
                                        """);
                        return;
                    }

                    if (!text.matches(USERNAME_REGEX)) {
                        messageService.sendMessage(chatId, """
                                ⚠️ Username noto‘g‘ri
                                                         
                                <b>a-z </b>, <b>0-9</b> va <b>_</b> belgilaridan foydalanishingiz mumkin.
                                Minimal uzunlik - <b>5</b> ta belgi.
                                """);
                        return;
                    }
                    user.setUsername(text.toLowerCase());
                    userService.update(user);
                    messageService.sendMessage(chatId, """
                            ✅ Username qabul qilindi
                                        
                            🔐 Endi akkauntingiz uchun parol yarating
                              ✅ Parol kamida:
                                  - 8 ta belgidan iborat bo‘lsin
                                  - harf va raqam bo‘lsin
                            """);
                    return;
                }

                if (!user.is_register() && user.getPassword() == null) {
                    if (text == null) {
                        messageService.sendMessage(chatId, "✍️ Iltimos, parol kiriting:");
                        return;
                    }
                    if (!text.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$")) {
                        messageService.sendMessage(chatId, """
                                ⚠️ Parol juda oddiy
                                                                
                                ✅ Parol kamida:
                                - 6 ta belgidan iborat bo‘lsin
                                - harf va raqam bo‘lsin""");
                        return;
                    }
                    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                    String hashedPassword = encoder.encode(text);
                    user.setPassword(hashedPassword);
                    user.set_register(true);
                    userService.update(user);
                    messageService.sendMessage(chatId, textService.startMessage());
                    return;
                }

                if (!appUtils.isJoinedChannel(user.getId(), new TextService())) {
                    if (update.hasCallbackQuery()) {
                        try {
                            Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
                            telegramBot.execute(new DeleteMessage(String.valueOf(chatId), messageId));
                        } catch (TelegramApiException e) {
                            _logger.error(e.getMessage());
                        }
                    }
                    return;
                }

                new UpdateHandler(user, update, applicationContext).handler();
            } else {
                UserEntity entity = new UserEntity();
                entity.setId(chatId);
                entity.setCreated_date(LocalDateTime.now());
                entity.setUpdated_date(LocalDateTime.now());
                entity.setStatus(UserStatus.ACTIVE);
                entity.setRole(UserRole.USER);
                entity.setStep(null);
                entity.setUsername(null);
                entity.setPassword(null);
                entity.setMediaCount(0);
                entity.setUserType(telegramUser.getIsPremium() != null ? (telegramUser.getIsPremium() ? UserType.PREMIUM : UserType.SIMPLE) : UserType.SIMPLE);
                entity.setUserAction(UserAction.START);
                entity.set_register(false);
                userService.insert(entity);

                messageService.sendMessage(chatId, "✍️ Iltimos, username kiriting:");
            }


        }
    }


}
