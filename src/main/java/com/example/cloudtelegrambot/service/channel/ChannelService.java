package com.example.cloudtelegrambot.service.channel;

import com.example.cloudtelegrambot.entity.channel.ChannelEntity;
import com.example.cloudtelegrambot.repository.channel.ChannelRepository;
import com.example.cloudtelegrambot.service.base.BaseService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Getter
@Service
@RequiredArgsConstructor
public class ChannelService implements BaseService<ChannelEntity, Long, ChannelRepository> {
    private final ChannelRepository repository;

    public Optional<ChannelEntity> findByChatId(Long chatId) {
        return repository.findByChatId(chatId);
    }
}
