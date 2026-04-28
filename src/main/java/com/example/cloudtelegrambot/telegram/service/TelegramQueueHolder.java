package com.example.cloudtelegrambot.telegram.service;

import org.springframework.stereotype.Component;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class TelegramQueueHolder {

    public final Queue<Runnable> queue = new ConcurrentLinkedQueue<>();

}
