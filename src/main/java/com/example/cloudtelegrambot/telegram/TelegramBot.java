package com.example.cloudtelegrambot.telegram;

import com.example.cloudtelegrambot.telegram.filter.AuthenticationFilter;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramWebhookBot;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class TelegramBot extends TelegramWebhookBot {
    @Getter
    @Value("${telegram.bot.name}")
    private String botName;

    @Getter
    @Value("${telegram.bot.token}")
    private String token;

    @Getter
    @Value("${telegram.bot.username}")
    private String botUsername;

    @Getter
    @Value("${telegram.server.child.path}")
    private String botPath;

    @Getter
    @Value("${telegram.server.url}")
    private String baseUrl;

    @Getter
    @Value("${telegram.bot.channelId}")
    private Long channelId;

    private final ApplicationContext applicationContext;

    private final ExecutorService workers;


    @Autowired
    public TelegramBot(@Value("${telegram.bot.token}") String botToken,
                       @Value("${telegram.server.worker.count}") Integer workerCount,
                       ApplicationContext applicationContext) {
        super(botToken);
        this.applicationContext = applicationContext;
        this.workers = Executors.newFixedThreadPool(workerCount);
    }

    @Override
    public BotApiMethod<?> onWebhookUpdateReceived(Update update) {
        AuthenticationFilter authenticationFilterController = applicationContext.getBean(AuthenticationFilter.class);
        workers.execute(() -> authenticationFilterController.handler(update));
        return null;
    }

}
