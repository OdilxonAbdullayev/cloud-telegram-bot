package com.example.cloudtelegrambot.telegram.service;

import com.example.cloudtelegrambot.telegram.service.TelegramQueueHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelegramQueueWorker {

    private final TelegramQueueHolder holder;

    private long lastSendTime = 0;

    @Scheduled(fixedDelay = 200)
    public void process() {

        Runnable task = holder.queue.poll();
        if (task == null) return;

        try {
            long now = System.currentTimeMillis();

            long wait = 1200 - (now - lastSendTime);

            if (wait > 0) {
                Thread.sleep(wait);
            }

            task.run();

            lastSendTime = System.currentTimeMillis();

        } catch (Exception ignored) {}
    }
}