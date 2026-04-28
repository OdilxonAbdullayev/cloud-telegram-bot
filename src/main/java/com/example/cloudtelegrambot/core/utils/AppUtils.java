package com.example.cloudtelegrambot.core.utils;

import com.example.cloudtelegrambot.core.Constants;
import com.example.cloudtelegrambot.service.channel.ChannelService;
import com.example.cloudtelegrambot.telegram.TelegramBot;
import com.example.cloudtelegrambot.telegram.service.KeyboardService;
import com.example.cloudtelegrambot.telegram.service.TextService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChat;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChatMember;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Chat;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;


import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AppUtils {
    private static final Logger _logger = LoggerFactory.getLogger(AppUtils.class);
    private final ChannelService channelService;
    private final TelegramBot telegramBot;


    public boolean isJoinedChannel(Long id, TextService textService) {
        try {
            List<String> targetChannel = new ArrayList<>();

            channelService.getList().forEach(channelEntity -> {
                String channelId = channelEntity.getChatId().toString();

                if (!channelId.startsWith("-100")) {
                    channelId = "-100" + channelId;
                }

                GetChatMember getChatMember = new GetChatMember();
                getChatMember.setChatId(channelId);
                getChatMember.setUserId(id);

                try {
                    ChatMember member = telegramBot.execute(getChatMember);

                    if (!member.getStatus().equalsIgnoreCase("member")
                            && !member.getStatus().equalsIgnoreCase("administrator")
                            && !member.getStatus().equalsIgnoreCase("creator")
                    ) {
                        GetChat getChat = new GetChat();
                        getChat.setChatId(channelId);

                        Chat chat = telegramBot.execute(getChat);
                        targetChannel.add(chat.getInviteLink());
                    }
                } catch (Exception e) {
                    _logger.error("isJoinedChannel: " + e.getMessage());
                }
            });

            if (!targetChannel.isEmpty()) {
                SendMessage sendMessage = new SendMessage();
                sendMessage.setChatId(id);
                sendMessage.setText(textService.getChooseChannelText());
                sendMessage.setParseMode(Constants.ParseMode.HTML);
                sendMessage.setReplyMarkup(KeyboardService.getChannelButton(targetChannel, textService));
                telegramBot.execute(sendMessage);
                return false;
            }

            return true;
        } catch (Exception e) {
            _logger.error("isJoinedChannel: " + e.getMessage());
            return true;
        }
    }

}
