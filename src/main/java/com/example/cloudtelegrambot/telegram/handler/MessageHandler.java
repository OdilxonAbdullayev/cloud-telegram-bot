package com.example.cloudtelegrambot.telegram.handler;

import com.example.cloudtelegrambot.core.Constants;
import com.example.cloudtelegrambot.entity.channel.ChannelEntity;
import com.example.cloudtelegrambot.entity.note.NoteEntity;
import com.example.cloudtelegrambot.entity.storage.StorageEntity;
import com.example.cloudtelegrambot.entity.storage.StorageType;
import com.example.cloudtelegrambot.entity.user.UserAction;
import com.example.cloudtelegrambot.entity.user.UserEntity;
import com.example.cloudtelegrambot.entity.user.UserRole;
import com.example.cloudtelegrambot.service.channel.ChannelService;
import com.example.cloudtelegrambot.service.note.NoteService;
import com.example.cloudtelegrambot.service.storage.StorageService;
import com.example.cloudtelegrambot.service.user.UserService;
import com.example.cloudtelegrambot.telegram.TelegramBot;
import com.example.cloudtelegrambot.telegram.service.*;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.MessageId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static com.example.cloudtelegrambot.core.Constants.BotCommand.*;
import static com.example.cloudtelegrambot.entity.user.UserAction.*;

@Component
@Scope("prototype")
@RequiredArgsConstructor
public class MessageHandler {
    private final Logger _logger = LoggerFactory.getLogger(MessageHandler.class);
    @Setter
    private UserEntity user;
    @Setter
    private Message message;
    @Setter
    private TextService textService;
    private final MessageService messageService;
    private final TelegramBot telegramBot;
    private final UserService userService;
    private final ChannelService channelService;
    private final TelegramQueueHolder telegramQueueHolder;
    private final StorageService storageService;
    private final NoteService noteService;

    private static final Map<Long, Integer> totalMap = new ConcurrentHashMap<>();
    private static final Map<Long, AtomicInteger> processedMap = new ConcurrentHashMap<>();
    private static final Map<Long, Long> lastMessageTime = new ConcurrentHashMap<>();

    public void handler() {
        //////////////////// START MESSAGE
        if (getText().equals("/start")) {
            messageService.sendMessage(getChatId(), textService.startMessage(), KeyboardService.getMainKeyboard(user, textService, telegramBot));
            user.setUserAction(UserAction.START);
            userService.update(user);
            return;
        }

        //////////////////// SAVE BUTTON
        if (getText().contains(textService.getSaveButtonText())) {
            messageService.sendMessage(getChatId(), textService.getChooseButton(""), KeyboardService.getStorageTypes());
            return;
        }

        //////////////////// DOWNLOAD
        if (getText().contains(textService.getDownloadButtonText())) {
            messageService.sendMessage(getChatId(), textService.enterPassword());
            user.setUserAction(ENTER_PASSWORD);
            userService.update(user);
            return;
        }

        //////////////////// STATISTICS BUTTON
        if (getText().contains(textService.getStatisticsButtonText())) {
            String stats = storageService.getUserStatistics(user.getId());

            messageService.sendMessage(getChatId(), stats);

            return;
        }

        //////////////////// MY NOTES
        if (getText().contains(textService.getRemindersButtonText())) {
            user.setUserAction(NOTE_MENU);
            userService.update(user);
            List<NoteEntity> notes = noteService.findByUserId(user.getId());
            messageService.sendMessage(getChatId(), textService.getNotes(), KeyboardService.getNotes(notes));
            return;
        }

        /////////////////// DELETE
        if (getText().contains(textService.getDeleteButtonText())) {
            messageService.sendMessage(getChatId(), "<b>✅ Bu funksiya tez orada qo'shiladi. \n\n <i>Hozircha yuklash bo'limi orqali siz o'chira olasiz</i> </b>");
            return;
        }

        /////////////////// HELP
        if (getText().contains(textService.getHelp())) {
            messageService.sendMessage(getChatId(), textService.getHelpText());
            return;
        }

        //////////////////// MY FAVORITES
        if (getText().contains(textService.getFavouriteButtonText())) {
            user.setUserAction(UserAction.FAVORITES_MENU);
            userService.update(user);

            List<StorageEntity> list = storageService.findByUserIdAndIsFavoriteTrue(user.getId());
            long imageCount = storageService.countByUserIdAndIsFavoriteTrueAndType(user.getId(), StorageType.IMAGE);
            long videoCount = storageService.countByUserIdAndIsFavoriteTrueAndType(user.getId(), StorageType.VIDEO);
            long fileCount = storageService.countByUserIdAndIsFavoriteTrueAndType(user.getId(), StorageType.FILE);
            long audioCount = storageService.countByUserIdAndIsFavoriteTrueAndType(user.getId(), StorageType.AUDIO);
            long passCount = storageService.countByUserIdAndIsFavoriteTrueAndType(user.getId(), StorageType.PASSWORD);

            messageService.sendMessage(
                    getChatId(),
                    "<b>⭐ Sevimlilar\n\nUmumiy soni: %s ta</b>".formatted(list.size()),
                    KeyboardService.getFavouriteMenu(imageCount, videoCount, fileCount, audioCount, passCount)
            );

            return;
        }

        if (user.getUserAction() == ENTER_PASSWORD) {
            String inputPassword = getText();
            String realPassword = user.getPassword();
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            boolean matches = encoder.matches(inputPassword, realPassword);

            if (realPassword == null || !matches) {
                messageService.sendMessage(
                        getChatId(),
                        textService.getWrongPassword()
                );
                return;
            }

            long image = storageService.countByUserIdAndType(user.getId(), StorageType.IMAGE);
            long video = storageService.countByUserIdAndType(user.getId(), StorageType.VIDEO);
            long file = storageService.countByUserIdAndType(user.getId(), StorageType.FILE);
            long audio = storageService.countByUserIdAndType(user.getId(), StorageType.AUDIO);
            long pass = storageService.countByUserIdAndType(user.getId(), StorageType.PASSWORD);

            messageService.sendMessage(getChatId(), "<b>Umumiy soni: %s ta</b>\n".formatted(image + video + file + audio + pass) + textService.getChooseButton(""),
                    KeyboardService.getDownloadType(image, video, file, audio, pass));
            user.setUserAction(DOWNLOAD_MENU);
            userService.update(user);
            return;
        }

        //////////////////// ADD NOTE TITLE
        if (user.getUserAction() == ADD_NOTE_TITLE) {
            user.setStep(getText());
            user.setUserAction(UserAction.ADD_NOTE_CONTENT);
            userService.update(user);

            messageService.sendMessage(
                    getChatId(),
                    "✍ Eslatma matnini kiriting:"
            );

            return;
        }

        //////////////////// ADD NOTE TEXT
        if (user.getUserAction() == ADD_NOTE_CONTENT) {
            NoteEntity note = new NoteEntity();
            note.setUserId(user.getId());
            note.setTitle(user.getStep());
            note.setContent(getText());
            note.setCreatedAt(LocalDateTime.now());
            noteService.insert(note);

            messageService.sendMessage(
                    getChatId(),
                    "✅ Eslatma saqlandi!"
            );

            List<NoteEntity> notes = noteService.findByUserId(user.getId());
            user.setUserAction(UserAction.NOTE_MENU);
            userService.update(user);
            messageService.sendMessage(getChatId(), textService.getNotes(),
                    KeyboardService.getNotes(notes));

            return;
        }

        //////////////////// EDIT NOTE TITLE
        if (user.getUserAction() == EDIT_NOTE_TITLE) {
            Long noteId = Long.parseLong(user.getStep());

            NoteEntity note = noteService.getOne(noteId).orElse(null);
            if (note == null) return;

            note.setTitle(getText());
            noteService.update(note);

            user.setUserAction(UserAction.EDIT_NOTE_CONTENT);
            user.setStep(String.valueOf(noteId));
            userService.update(user);

            messageService.sendMessage(getChatId(), "✍ Yangi matn kiriting:");

            return;
        }

        //////////////////// EDIT NOTE TEXT
        if (user.getUserAction() == EDIT_NOTE_CONTENT) {
            Long noteId = Long.parseLong(user.getStep());

            NoteEntity note = noteService.getOne(noteId).orElse(null);
            if (note == null) return;

            note.setContent(getText());
            noteService.update(note);

            messageService.sendMessage(getChatId(), "✅ Eslatma yangilandi!");
            List<NoteEntity> notes = noteService.findByUserId(user.getId());
            user.setUserAction(UserAction.NOTE_MENU);
            userService.update(user);
            messageService.sendMessage(getChatId(), textService.getNotes(),
                    KeyboardService.getNotes(notes));

            return;
        }

        //////////////////// SEND PHOTOS, VIDEOS, ....
        if (user.getUserAction() == SEND_SAVED_THINGS) {
            System.out.println("message: " + message);
            Long userId = getChatId();
            StorageType type = detectType(message);

            // ❌ media bo‘lmasa skip
            if (type == null) {
                return;
            }


            // ❌ user tanlagan step bilan mos emas bo‘lsa skip
            if (user.getStep() == null || !user.getStep().equalsIgnoreCase(type.name().toLowerCase())) {
                messageService.sendMessage(getChatId(),
                        "🚫 Yuborgan habaringiz siz tanlagan turga mos emas",
                        KeyboardService.backButton(CALL_MAIN_MENU));
                return;
            }

            // 📦 count logic
            totalMap.put(userId, totalMap.getOrDefault(userId, 0) + 1);
            processedMap.putIfAbsent(userId, new AtomicInteger(0));
            lastMessageTime.put(userId, System.currentTimeMillis());

            telegramQueueHolder.queue.add(() -> {
                if (telegramQueueHolder.queue.size() > 2000) {
                    messageService.sendMessage(userId, "❗\uFE0F Birozdan so'ng qayta urinib ko'ring");
                }

                // 🚀 1. COPY TO CHANNEL
                MessageId messageId = messageService.safeCopyMessage(telegramBot.getChannelId(), userId, message.getMessageId(), type, user.getUsername());

                // 📦 2. SAVE TO DATABASE
                StorageEntity storage = new StorageEntity();
                storage.setUserId(user.getId());
                storage.setType(type);
                storage.setMessageId(messageId.getMessageId().intValue());
                storage.setFavorite(false);
                storage.setCreatedAt(LocalDateTime.now());

                storageService.insert(storage);

                // SEND INFO TO CHANNEL ABOUT PASSWORD
                messageService.sendMessage(telegramBot.getChannelId(), messageId.getMessageId().intValue(), "\uD83D\uDC64 Yuboruvchi: %s\n\uD83C\uDD94ID: %s\nℹ\uFE0FTuri: #%s"
                        .formatted(user.getUsername(), userId, type));

                int done = processedMap.get(userId).incrementAndGet();
                int total = totalMap.get(userId);

                if (total == 1 || done == total) {
                    totalMap.remove(userId);
                    processedMap.remove(userId);
                    lastMessageTime.remove(userId);

                    user.setUserAction(START);
                    userService.update(user);

                    messageService.sendMessage(
                            getChatId(),
                            "Saqlandi ✅",
                            KeyboardService.getMainKeyboard(user, textService, telegramBot)
                    );
                }

                long now = System.currentTimeMillis();
                long lastTime = lastMessageTime.get(userId);

                // ✅ FINAL MESSAGE
                if ((done == total && now - lastTime > 1500)) {
                    totalMap.remove(userId);
                    processedMap.remove(userId);
                    lastMessageTime.remove(userId);
                    user.setUserAction(START);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), "Saqlandi ✅", KeyboardService.getMainKeyboard(user, textService, telegramBot));
                }
            });

            return;
        }


        //////////////////// ADMIN PANEL
        if (user.getRole() == UserRole.ADMIN) {
            switch (getText()) {
                case BUTTON_STATISTIC -> {
                    user.setUserAction(MENU_STATISTICS);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.getStatistic(userService.getStatisticMap()), KeyboardService.backButton(CALL_MAIN_MENU));
                    return;
                }
                case BUTTON_CHANNEL -> {
                    user.setUserAction(CHANNEL_MENU);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.getChooseButton("Kannallardan"), KeyboardService.getChannels(channelService.getList()));
                    return;
                }
                case BUTTON_ADMIN -> {
                    user.setUserAction(ADMIN_MENU);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.getChooseButton("Adminlardan"), KeyboardService.getAdmins(userService.findByRole(UserRole.ADMIN)));
                    return;
                }
                case BUTTON_SEND_MESSAGE -> {
                    user.setUserAction(ENTER_MESSAGE_TO_SEND);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.enterData("Xabarni"), KeyboardService.backButton(CALL_MAIN_MENU));
                    return;
                }
            }

            if (user.getUserAction().isEnterValue()) {
                if (user.getUserAction() == UserAction.ADD_CHANNEL) {
                    long channelId;
                    try {
                        channelId = Long.parseLong(getText());
                    } catch (NumberFormatException e) {
                        _logger.error(e.getMessage());
                        messageService.sendMessage(getChatId(), Constants.ResponseMessage.PLEASE_ENTER_ONLY_NUMBER);
                        return;
                    }

                    if (channelService.findByChatId(channelId).isPresent()) {
                        messageService.sendMessage(getChatId(), Constants.ResponseMessage.DATA_ALREADY_EXISTS);
                        user.setUserAction(CHANNEL_MENU);
                        userService.update(user);
                        messageService.sendMessage(getChatId(), textService.getChooseButton("Kannallardan"), KeyboardService.getChannels(channelService.getList()));
                        return;
                    }

                    ChannelEntity entity = new ChannelEntity();
                    entity.setChatId(channelId);
                    entity.setUser(user);
                    channelService.insert(entity);
                    user.setUserAction(CHANNEL_MENU);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.getChooseButton("Kannallardan"), KeyboardService.getChannels(channelService.getList()));
                    return;
                }

                if (user.getUserAction() == UserAction.ADD_ADMIN) {
                    long adminId;
                    try {
                        adminId = Long.parseLong(getText());
                    } catch (NumberFormatException e) {
                        _logger.error(e.getMessage());
                        messageService.sendMessage(getChatId(), Constants.ResponseMessage.PLEASE_ENTER_ONLY_NUMBER);
                        return;
                    }


                    Optional<UserEntity> targetUser = userService.getOne(adminId);
                    user.setUserAction(ADMIN_MENU);

                    if (targetUser.isEmpty()) {
                        userService.update(user);
                        messageService.sendMessage(getChatId(), Constants.ResponseMessage.DATA_NOT_EXISTS_IN_SYSTEM);
                        messageService.sendMessage(getChatId(), textService.getChooseButton("Adminlardan"), KeyboardService.getAdmins(userService.findByRole(UserRole.ADMIN)));
                        return;
                    }
                    UserEntity beAdminUser = targetUser.get();
                    beAdminUser.setRole(UserRole.ADMIN);
                    userService.update(beAdminUser);
                    userService.update(user);
                    messageService.sendMessage(getChatId(), textService.getChooseButton("Adminlardan"), KeyboardService.getAdmins(userService.findByRole(UserRole.ADMIN)));
                    return;
                }
            }
        }
    }

    public void deleteMessage() {
        try {
            DeleteMessage deleteMessage = new DeleteMessage();
            deleteMessage.setChatId(getChatId());
            deleteMessage.setMessageId(message.getMessageId());
            telegramBot.execute(deleteMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public void deleteMessage(Integer messageId) {
        try {
            DeleteMessage deleteMessage = new DeleteMessage();
            deleteMessage.setChatId(getChatId());
            deleteMessage.setMessageId(messageId);
            telegramBot.execute(deleteMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public void deleteMessage(Long chatId, Integer messageId) {
        try {
            DeleteMessage deleteMessage = new DeleteMessage();
            deleteMessage.setChatId(chatId);
            deleteMessage.setMessageId(messageId);
            telegramBot.execute(deleteMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    private StorageType detectType(Message message) {
        if (message.getPhoto() != null) return StorageType.IMAGE;
        if (message.getVideo() != null) return StorageType.VIDEO;
        if (message.getVoice() != null) return StorageType.AUDIO;
        if (message.getDocument() != null) return StorageType.FILE;
        if (user.getStep().equalsIgnoreCase("password")) return StorageType.PASSWORD;

        return null;
    }

    public Long getChatId() {
        return message.getChatId();
    }

    public String getText() {
        return message.getText() == null ? "" : message.getText();
    }
}
