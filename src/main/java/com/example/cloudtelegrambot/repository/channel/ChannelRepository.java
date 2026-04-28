package com.example.cloudtelegrambot.repository.channel;

import com.example.cloudtelegrambot.entity.channel.ChannelEntity;
import com.example.cloudtelegrambot.repository.base.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChannelRepository extends BaseRepository<ChannelEntity, Long> {

    Optional<ChannelEntity> findByChatId(Long chatId);

}
