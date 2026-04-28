package com.example.cloudtelegrambot.telegram.service;

import com.example.cloudtelegrambot.core.Constants;
import com.example.cloudtelegrambot.entity.channel.ChannelEntity;
import com.example.cloudtelegrambot.entity.note.NoteEntity;
import com.example.cloudtelegrambot.entity.storage.StorageEntity;
import com.example.cloudtelegrambot.entity.storage.StorageType;
import com.example.cloudtelegrambot.entity.user.UserEntity;
import com.example.cloudtelegrambot.entity.user.UserRole;
import com.example.cloudtelegrambot.telegram.TelegramBot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.awt.print.Pageable;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import static com.example.cloudtelegrambot.core.Constants.BotCommand.*;

@Component
public class KeyboardService {
    private static final SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyy HH:mm:ss");
    private static final DecimalFormat decimalFormat = new DecimalFormat("#,###.##");
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM HH:mm", new Locale("uz"));


    public static InlineKeyboardMarkup getChannelButton(List<String> list, TextService textService) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        list.forEach(entity -> {
            InlineKeyboardButton schoolButton = new InlineKeyboardButton();
            schoolButton.setText(textService.getJoinChannelText());
            schoolButton.setUrl(entity);
            buttons.add(List.of(schoolButton));
        });

        InlineKeyboardButton resultButton = new InlineKeyboardButton();

        resultButton.setText(textService.getCheckChannelText());
        resultButton.setCallbackData(Constants.BotCommand.CALL_CHANNEL_RESULT);

        buttons.add(List.of(resultButton));

        inlineKeyboardMarkup.setKeyboard(buttons);

        return inlineKeyboardMarkup;
    }

    public static InlineKeyboardMarkup backButton(String key) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();

        InlineKeyboardButton inlineKeyboardButton = new InlineKeyboardButton(Constants.BotCommand.BACK_BUTTON_TEXT);
        inlineKeyboardButton.setCallbackData(key);

        inlineKeyboardMarkup.setKeyboard(List.of(
                List.of(inlineKeyboardButton)
        ));

        return inlineKeyboardMarkup;
    }

    public static ReplyKeyboard getMainKeyboard(UserEntity user, TextService textService, TelegramBot telegramBot) {
        ReplyKeyboardMarkup reply = new ReplyKeyboardMarkup();

        List<KeyboardRow> rows = new ArrayList<>();

        KeyboardButton saveButton = new KeyboardButton(textService.getSaveButtonText());
        KeyboardButton downloadButton = new KeyboardButton(textService.getDownloadButtonText());
        KeyboardButton reminderButton = new KeyboardButton(textService.getRemindersButtonText());
        KeyboardButton favouriteButton = new KeyboardButton(textService.getFavouriteButtonText());
        KeyboardButton deleteButton = new KeyboardButton(textService.getDeleteButtonText());
        KeyboardButton statistics = new KeyboardButton(textService.getStatisticsButtonText());
        KeyboardButton help = new KeyboardButton(textService.getHelp());

        rows.add(new KeyboardRow(List.of(saveButton, downloadButton)));
        rows.add(new KeyboardRow(List.of(reminderButton, favouriteButton)));
        rows.add(new KeyboardRow(List.of(deleteButton, statistics, help)));

        if (user.getRole() == UserRole.ADMIN) {
            KeyboardButton statisticButton = new KeyboardButton(Constants.BotCommand.BUTTON_STATISTIC);
            KeyboardButton channelButton = new KeyboardButton(Constants.BotCommand.BUTTON_CHANNEL);
            KeyboardButton adminButton = new KeyboardButton(BUTTON_ADMIN);
            KeyboardButton sendMessageButton = new KeyboardButton(BUTTON_SEND_MESSAGE);

            rows.add(new KeyboardRow(List.of(adminButton, statisticButton)));
            rows.add(new KeyboardRow(List.of(channelButton, sendMessageButton)));
        }

        reply.setKeyboard(rows);
        reply.setResizeKeyboard(true);
        return reply;
    }

    public static InlineKeyboardMarkup getChannels(List<ChannelEntity> channels) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        channels.forEach(channelEntity -> {
            InlineKeyboardButton schoolButton = new InlineKeyboardButton();

            schoolButton.setText(String.valueOf(channelEntity.getChatId()));
            schoolButton.setCallbackData(Constants.BotCommand.CALLBACK_EMPTY);

            InlineKeyboardButton deleteButton = new InlineKeyboardButton();

            deleteButton.setText(Constants.BotCommand.BUTTON_DELETE);
            deleteButton.setCallbackData(Constants.BotCommand.DELETE_CHANNEL + channelEntity.getId());

            buttons.add(List.of(schoolButton, deleteButton));
        });

        InlineKeyboardButton backButton = new InlineKeyboardButton();

        backButton.setText(Constants.BotCommand.BACK_BUTTON_TEXT);
        backButton.setCallbackData(Constants.BotCommand.CALL_MAIN_MENU);

        InlineKeyboardButton addButton = new InlineKeyboardButton();

        addButton.setText(Constants.BotCommand.BUTTON_ADD);
        addButton.setCallbackData(Constants.BotCommand.ADD_CHANNEL);

        buttons.add(List.of(addButton, backButton));

        inlineKeyboardMarkup.setKeyboard(buttons);

        return inlineKeyboardMarkup;
    }

    public static InlineKeyboardMarkup getAdmins(List<UserEntity> admins) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        admins.forEach(channelEntity -> {
            InlineKeyboardButton schoolButton = new InlineKeyboardButton();

            schoolButton.setText(String.valueOf(channelEntity.getId()));
            schoolButton.setCallbackData(Constants.BotCommand.CALLBACK_EMPTY);

            InlineKeyboardButton deleteButton = new InlineKeyboardButton();

            deleteButton.setText(Constants.BotCommand.BUTTON_DELETE);
            deleteButton.setCallbackData(DELETE_ADMIN + channelEntity.getId());

            buttons.add(List.of(schoolButton, deleteButton));
        });

        InlineKeyboardButton backButton = new InlineKeyboardButton();

        backButton.setText(Constants.BotCommand.BACK_BUTTON_TEXT);
        backButton.setCallbackData(Constants.BotCommand.CALL_MAIN_MENU);

        InlineKeyboardButton addButton = new InlineKeyboardButton();

        addButton.setText(Constants.BotCommand.BUTTON_ADD);
        addButton.setCallbackData(ADD_ADMIN);

        buttons.add(List.of(addButton, backButton));

        inlineKeyboardMarkup.setKeyboard(buttons);

        return inlineKeyboardMarkup;
    }

    public static InlineKeyboardMarkup getStorageTypes() {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        InlineKeyboardButton image = new InlineKeyboardButton();
        image.setText(IMAGE_BUTTON_TEXT);
        image.setCallbackData(IMAGE_BUTTON);

        InlineKeyboardButton video = new InlineKeyboardButton();
        video.setText(VIDEO_BUTTON_TEXT);
        video.setCallbackData(VIDEO_BUTTON);

        InlineKeyboardButton file = new InlineKeyboardButton();
        file.setText(FILE_BUTTON_TEXT);
        file.setCallbackData(FILE_BUTTON);

        InlineKeyboardButton audio = new InlineKeyboardButton();
        audio.setText(AUDIO_BUTTON_TEXT);
        audio.setCallbackData(AUDIO_BUTTON);

        InlineKeyboardButton password = new InlineKeyboardButton();
        password.setText(PASSWORD_BUTTON_TEXT);
        password.setCallbackData(PASSWORD_BUTTON);

        InlineKeyboardButton backButton = new InlineKeyboardButton();
        backButton.setText(Constants.BotCommand.BACK_BUTTON_TEXT);
        backButton.setCallbackData(Constants.BotCommand.CALL_MAIN_MENU);

        buttons.add(List.of(image, video, audio));
        buttons.add(List.of(file, password));
        buttons.add(List.of(backButton));

        inlineKeyboardMarkup.setKeyboard(buttons);

        return inlineKeyboardMarkup;
    }

    public static InlineKeyboardMarkup getNotes(List<NoteEntity> notes) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        notes.forEach(note -> {
            InlineKeyboardButton noteButton = new InlineKeyboardButton();

            noteButton.setText(note.getTitle());
            noteButton.setCallbackData(Constants.BotCommand.NOTE_VIEW + note.getId());

            buttons.add(List.of(noteButton));
        });

        InlineKeyboardButton backButton = new InlineKeyboardButton();

        backButton.setText(Constants.BotCommand.BACK_BUTTON_TEXT);
        backButton.setCallbackData(Constants.BotCommand.CALL_MAIN_MENU);

        InlineKeyboardButton addButton = new InlineKeyboardButton();

        addButton.setText(Constants.BotCommand.BUTTON_ADD);
        addButton.setCallbackData(ADD_NOTE);

        buttons.add(List.of(addButton, backButton));

        inlineKeyboardMarkup.setKeyboard(buttons);

        return inlineKeyboardMarkup;
    }

    public static InlineKeyboardMarkup getNotesButton(Long noteId) {
        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();

        InlineKeyboardButton edit = new InlineKeyboardButton();
        edit.setText("✏️ Tahrirlash");
        edit.setCallbackData(EDIT_NOTE + noteId);

        InlineKeyboardButton delete = new InlineKeyboardButton();
        delete.setText("🗑 O‘chirish");
        delete.setCallbackData(DELETE_NOTE + noteId);

        InlineKeyboardButton backButton = new InlineKeyboardButton();

        backButton.setText(Constants.BotCommand.BACK_BUTTON_TEXT);
        backButton.setCallbackData(Constants.BotCommand.CALL_MAIN_MENU);

        keyboard.setKeyboard(List.of(List.of(edit, delete), List.of(backButton)));
        return keyboard;
    }

    public static InlineKeyboardMarkup getFavouriteMenu(Long imageCount, Long videoCount, Long fileCount, Long audioCount, Long passCount) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        InlineKeyboardButton image = new InlineKeyboardButton();
        image.setText("\uD83D\uDDBC " + IMAGE_BUTTON_TEXT + " (%s)".formatted(imageCount));
        image.setCallbackData(FAVORITE_TYPE_BUTTON + "IMAGE");

        InlineKeyboardButton video = new InlineKeyboardButton();
        video.setText("\uD83C\uDFAC " + VIDEO_BUTTON_TEXT + " (%s)".formatted(videoCount));
        video.setCallbackData(FAVORITE_TYPE_BUTTON + "VIDEO");

        InlineKeyboardButton file = new InlineKeyboardButton();
        file.setText("\uD83D\uDCC4 " + FILE_BUTTON_TEXT + " (%s)".formatted(fileCount));
        file.setCallbackData(FAVORITE_TYPE_BUTTON + "FILE");

        InlineKeyboardButton audio = new InlineKeyboardButton();
        audio.setText("\uD83C\uDFB5 " + AUDIO_BUTTON_TEXT + " (%s)".formatted(audioCount));
        audio.setCallbackData(FAVORITE_TYPE_BUTTON + "AUDIO");

        InlineKeyboardButton password = new InlineKeyboardButton();
        password.setText("\uD83D\uDD11 " + PASSWORD_BUTTON_TEXT + " (%s)".formatted(passCount));
        password.setCallbackData(FAVORITE_TYPE_BUTTON + "PASSWORD");

        InlineKeyboardButton backButton = new InlineKeyboardButton();
        backButton.setText(Constants.BotCommand.BACK_BUTTON_TEXT);
        backButton.setCallbackData(Constants.BotCommand.CALL_MAIN_MENU);

        buttons.add(List.of(image, video, audio));
        buttons.add(List.of(file, password));
        buttons.add(List.of(backButton));

        inlineKeyboardMarkup.setKeyboard(buttons);

        return inlineKeyboardMarkup;
    }


    public static InlineKeyboardMarkup getFavoritesByType(StorageType type, List<StorageEntity> list, Page<StorageEntity> result, int page) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // 📌 elementlar
        for (StorageEntity s : list) {
            InlineKeyboardButton btn = new InlineKeyboardButton();
            btn.setText(buildLabel(s)); // sen yozgan method
            btn.setCallbackData(FAVORITE_VIEW + s.getId());

            rows.add(List.of(btn));
        }

        // ➡️ next tugma
        if (result.hasNext()) {
            InlineKeyboardButton next = new InlineKeyboardButton();
            next.setText("➡️");
            next.setCallbackData(FAVORITE_PAGE + type + "_" + (page + 1));

            rows.add(List.of(next));
        }

        InlineKeyboardMarkup kb = new InlineKeyboardMarkup();
        kb.setKeyboard(rows);
        return kb;
    }

    public static String buildLabel(StorageEntity s) {
        String icon = switch (s.getType()) {
            case IMAGE -> "🖼 Rasm";
            case VIDEO -> "🎬 Video";
            case AUDIO -> "🎵 Audio";
            case FILE -> "📄 Fayl";
            case PASSWORD -> "🔑 Parol";
        };

        return icon + " • " + s.getCreatedAt().format(FORMATTER);
    }

    public static InlineKeyboardMarkup getFavoriteMessage(Long storageId) {
        // 🔘 Sevimlidan olish
        InlineKeyboardButton removeFav = new InlineKeyboardButton();
        removeFav.setText("❌ Sevimlidan olish");
        removeFav.setCallbackData(FAVORITE_REMOVE + storageId);

        // 🗑 O‘chirish
        InlineKeyboardButton deleteBtn = new InlineKeyboardButton();
        deleteBtn.setText("❌");
        deleteBtn.setCallbackData(FAVORITE_REMOVE_MESSAGE + storageId);

        InlineKeyboardMarkup kb = new InlineKeyboardMarkup();
        kb.setKeyboard(List.of(List.of(removeFav, deleteBtn)));
        return kb;
    }

    public static InlineKeyboardMarkup getDownloadType(long imgCount, long videoCount, long fileCount, long audioCount, long passCount) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();

        InlineKeyboardButton image = new InlineKeyboardButton();
        image.setText("\uD83D\uDDBC " + IMAGE_BUTTON_TEXT + " (%s)".formatted(imgCount));
        image.setCallbackData(DOWNLOAD_BY_TYPE_BUTTON + "IMAGE");

        InlineKeyboardButton video = new InlineKeyboardButton();
        video.setText("\uD83C\uDFAC " + VIDEO_BUTTON_TEXT + " (%s)".formatted(videoCount));
        video.setCallbackData(DOWNLOAD_BY_TYPE_BUTTON + "VIDEO");

        InlineKeyboardButton file = new InlineKeyboardButton();
        file.setText("\uD83D\uDCC4 " + FILE_BUTTON_TEXT + " (%s)".formatted(fileCount));
        file.setCallbackData(DOWNLOAD_BY_TYPE_BUTTON + "FILE");

        InlineKeyboardButton audio = new InlineKeyboardButton();
        audio.setText("\uD83C\uDFB5 " + AUDIO_BUTTON_TEXT + " (%s)".formatted(audioCount));
        audio.setCallbackData(DOWNLOAD_BY_TYPE_BUTTON + "AUDIO");

        InlineKeyboardButton password = new InlineKeyboardButton();
        password.setText("\uD83D\uDD11 " + PASSWORD_BUTTON_TEXT + " (%s)".formatted(passCount));
        password.setCallbackData(DOWNLOAD_BY_TYPE_BUTTON + "PASSWORD");

        InlineKeyboardButton backButton = new InlineKeyboardButton();
        backButton.setText(Constants.BotCommand.BACK_BUTTON_TEXT);
        backButton.setCallbackData(Constants.BotCommand.CALL_MAIN_MENU);

        buttons.add(List.of(image, video, audio));
        buttons.add(List.of(file, password));
        buttons.add(List.of(backButton));

        inlineKeyboardMarkup.setKeyboard(buttons);

        return inlineKeyboardMarkup;
    }

    public static InlineKeyboardMarkup getDownloadActions(Long id) {
        InlineKeyboardButton fav = new InlineKeyboardButton();
        fav.setText("⭐ Sevimlilarga qo‘shish");
        fav.setCallbackData(FAVORITE_ADD + id);

        InlineKeyboardButton delete = new InlineKeyboardButton();
        delete.setText("🗑 O‘chirish");
        delete.setCallbackData(DELETE_STORAGE + id);

        InlineKeyboardMarkup kb = new InlineKeyboardMarkup();
        kb.setKeyboard(List.of(List.of(fav, delete)));

        return kb;
    }
}
