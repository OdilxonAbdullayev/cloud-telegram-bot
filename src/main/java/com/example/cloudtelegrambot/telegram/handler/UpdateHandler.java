package com.example.cloudtelegrambot.telegram.handler;

import com.example.cloudtelegrambot.entity.user.UserEntity;
import com.example.cloudtelegrambot.telegram.service.TextService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.telegram.telegrambots.meta.api.objects.Update;


import java.util.ResourceBundle;

public class UpdateHandler {
    private static final Logger _logger = LoggerFactory.getLogger(UpdateHandler.class);
    private final UserEntity user;
    private final Update update;
    private final ApplicationContext applicationContext;

    public UpdateHandler(UserEntity user, Update update, ApplicationContext applicationContext) {
        this.user = user;
        this.update = update;
        this.applicationContext = applicationContext;
    }

    public void handler() {
        try {
            if (update.hasMessage()) {
                MessageHandler messageHandler = applicationContext.getBean(MessageHandler.class);
                messageHandler.setUser(user);
                messageHandler.setMessage(update.getMessage());
                messageHandler.setTextService(new TextService());
                messageHandler.handler();
            } else if (update.hasCallbackQuery()) {
                CallbackHandler callbackHandler = applicationContext.getBean(CallbackHandler.class);
                callbackHandler.setUser(user);
                callbackHandler.setCallbackQuery(update.getCallbackQuery());
                callbackHandler.setTextService(new TextService());
                callbackHandler.handler();
            } else {
                _logger.info("Unsupported update: ");
            }
        } catch (
                Exception e) {
            _logger.error(e.getMessage());
        }
    }

}
