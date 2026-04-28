package com.example.cloudtelegrambot.telegram.service;

import com.example.cloudtelegrambot.core.Constants;
import com.example.cloudtelegrambot.entity.storage.StorageType;
import com.example.cloudtelegrambot.telegram.TelegramBot;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.CopyMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendAudio;
import org.telegram.telegrambots.meta.api.methods.send.SendMediaGroup;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendVideo;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.MessageId;
import org.telegram.telegrambots.meta.api.objects.media.*;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MessageService {
    private static final Logger _logger = LoggerFactory.getLogger(MessageService.class);
    private final TelegramBot telegramBot;

    public void sendMessage(Long chatId, String text) {
        try {
            SendMessage sendMessage = new SendMessage();

            sendMessage.setChatId(chatId);
            sendMessage.setText(text);
            sendMessage.setParseMode("HTML");

            telegramBot.execute(sendMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public void sendMessage(Long chatId, Integer replyMessageId, String text) {
        try {
            SendMessage sendMessage = new SendMessage();

            sendMessage.setChatId(chatId);
            sendMessage.setReplyToMessageId(replyMessageId);
            sendMessage.setText(text);
            sendMessage.setParseMode("HTML");

            telegramBot.execute(sendMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public Message sendMessage(Long chatId, String text, Boolean isProtected) {
        try {
            SendMessage sendMessage = new SendMessage();

            sendMessage.setChatId(chatId);
            sendMessage.setText(text);
            sendMessage.setParseMode("HTML");

            return telegramBot.execute(sendMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
        return null;
    }

    public void sendMessage(Long chatId, String text, ReplyKeyboard replyKeyboardMarkup) {
        try {
            SendMessage sendMessage = new SendMessage();

            sendMessage.setChatId(chatId);
            sendMessage.setText(text);
            sendMessage.setParseMode(Constants.ParseMode.HTML);
            sendMessage.setReplyMarkup(replyKeyboardMarkup);
            sendMessage.disableWebPagePreview();

            telegramBot.execute(sendMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    private String checker(String value, Integer maxLength) {
        if (value.length() > maxLength) {
            return "Siz kiritgan qiymat %d - ta belgidan oshmasligi kerak!".formatted(maxLength);
        }
        return null;
    }

    public void showAlert(String text, String callbackQueryId) {
        try {
            AnswerCallbackQuery answerCallbackQuery = new AnswerCallbackQuery();

            answerCallbackQuery.setCallbackQueryId(callbackQueryId);
            answerCallbackQuery.setText(text);
            answerCallbackQuery.setShowAlert(true);

            telegramBot.execute(answerCallbackQuery);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public void notShowAlert(String text, String callbackQueryId) {
        try {
            AnswerCallbackQuery answerCallbackQuery = new AnswerCallbackQuery();

            answerCallbackQuery.setCallbackQueryId(callbackQueryId);
            answerCallbackQuery.setText(text);
            answerCallbackQuery.setShowAlert(false);

            telegramBot.execute(answerCallbackQuery);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public MessageId copyMessage(Long chatId, Long fromChatId, Integer messageId) {
        try {
            CopyMessage copyMessage = new CopyMessage();

            copyMessage.setFromChatId(fromChatId);
            copyMessage.setChatId(chatId);
            copyMessage.setMessageId(messageId);

            return telegramBot.execute(copyMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
            return null;
        }
    }

    public void copyMessage(Long chatId, Long fromChatId, Long messageId, String text) {
        try {
            CopyMessage copyMessage = new CopyMessage();

            String mainChatId = String.valueOf(fromChatId);

            if (!mainChatId.startsWith("-100")) {
                mainChatId = "-100" + mainChatId;
            }

            copyMessage.setFromChatId(mainChatId);
            copyMessage.setChatId(chatId);
            copyMessage.setMessageId(Math.toIntExact(messageId));
            copyMessage.setCaption(text);
            copyMessage.setParseMode(Constants.ParseMode.HTML);

            telegramBot.execute(copyMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public void copyMessage(Long chatId, Long fromChatId, Long messageId, String text, ReplyKeyboard replyKeyboardMarkup) {
        try {
            CopyMessage copyMessage = new CopyMessage();

            String mainChatId = String.valueOf(fromChatId);

            if (!mainChatId.startsWith("-100")) {
                mainChatId = "-100" + mainChatId;
            }

            copyMessage.setFromChatId(mainChatId);
            copyMessage.setChatId(chatId);
            copyMessage.setMessageId(Math.toIntExact(messageId));
            copyMessage.setCaption(text);
            copyMessage.setParseMode(Constants.ParseMode.HTML);
            copyMessage.setReplyMarkup(replyKeyboardMarkup);

            telegramBot.execute(copyMessage);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
    }

    public Message sendVideo(Long chatid, String url, String fileName) {
        try {
            URL targetUrl = new URL(url);
            try (InputStream stream = targetUrl.openStream()) {
                SendVideo sendVideo = new SendVideo();

                InputFile inputFile = new InputFile(stream, fileName);

                sendVideo.setChatId(chatid);
                sendVideo.setVideo(inputFile);

                return telegramBot.execute(sendVideo);
            } catch (
                    Exception e) {
                _logger.error(e.getMessage());
            }
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
        return null;
    }

    public Message sendAudio(Long chatid, String url, String fileName) {
        try {
            URL targetUrl = new URL(url);
            try (InputStream stream = targetUrl.openStream()) {
                SendAudio sendVideo = new SendAudio();

                InputFile inputFile = new InputFile(stream, fileName);

                sendVideo.setChatId(chatid);
                sendVideo.setAudio(inputFile);

                return telegramBot.execute(sendVideo);
            } catch (
                    Exception e) {
                _logger.error(e.getMessage());
            }
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
        return null;
    }

    public Message sendAudio(Long chatid, String path, boolean isFile) {
        try {
            SendAudio sendVideo = new SendAudio();

            InputFile inputFile = new InputFile(new File(path));

            sendVideo.setChatId(chatid);
            sendVideo.setAudio(inputFile);

            return telegramBot.execute(sendVideo);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
        return null;
    }

    public Message sendVideo(Long chatid, String path, boolean isFile) {
        try {
            SendVideo sendVideo = new SendVideo();

            InputFile inputFile = new InputFile(new File(path));

            sendVideo.setChatId(chatid);
            sendVideo.setVideo(inputFile);

            return telegramBot.execute(sendVideo);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
        return null;
    }

    public Message sendVideo(Long chatid, String url) {
        try {
            SendVideo sendVideo = new SendVideo();
            InputFile inputFile = new InputFile(url);
            sendVideo.setChatId(chatid);
            sendVideo.setVideo(inputFile);
            return telegramBot.execute(sendVideo);
        } catch (Exception e) {
            _logger.error(e.getMessage());
        }
        return null;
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

    public MessageId safeCopyMessage(Long chatId, Long fromChatId, Integer messageId, StorageType type, String username) {
        int attempt = 0;
        while (attempt < 3) {
            try {
                CopyMessage copy = new CopyMessage();
                copy.setFromChatId(fromChatId);
                copy.setChatId(chatId);
                copy.setMessageId(messageId);
                copy.setCaption("\uD83D\uDC64 Yuboruvchi: %s\n\uD83C\uDD94ID: %s\nℹ\uFE0FTuri: #%s"
                        .formatted(username, fromChatId, type));

                return telegramBot.execute(copy);

            } catch (Exception e) {

                if (e.getMessage() != null && e.getMessage().contains("429")) {
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException ignored) {
                    }
                }

                attempt++;
            }
        }

        return null;
    }

    public void copyMessageWithKeyboard(Long chatId, Long fromChatId, Integer messageId, InlineKeyboardMarkup keyboard) {
        try {
            CopyMessage copy = new CopyMessage();
            copy.setChatId(chatId.toString());
            copy.setCaption("");
            copy.setFromChatId(fromChatId.toString());
            copy.setMessageId(messageId);
            copy.setReplyMarkup(keyboard);

            telegramBot.execute(copy);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<LocalDate> paginate(List<LocalDate> dates, int page, int size) {
        int from = page * size;
        int to = Math.min(from + size, dates.size());

        if (from >= dates.size()) return List.of();

        return dates.subList(from, to);
    }

}
