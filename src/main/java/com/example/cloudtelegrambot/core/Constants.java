package com.example.cloudtelegrambot.core;

public interface Constants {
    interface ParseMode {
        String HTML = "HTML";
        String MARKDOWN = "Markdown";
        String MARKDOWN_V2 = "MarkdownV2";
    }

    interface BotCommand {
        String BUTTON_START_MESSAGE = "\uD83D\uDCAC Start xabarlari";
        String ADD_START_MESSAGE = "addStartMessage";
        String DELETE_START_MESSAGE = "start-d=";

        String CALL_MAIN_MENU = "mainMenu";
        String CALL_LANG = "language=";

        String IMAGE_BUTTON_TEXT = "Rasm";
        String IMAGE_BUTTON = "image=";
        String VIDEO_BUTTON_TEXT = "Video";
        String VIDEO_BUTTON = "video=";
        String FILE_BUTTON_TEXT = "Fayl";
        String FILE_BUTTON = "file=";
        String AUDIO_BUTTON_TEXT = "Audio";
        String AUDIO_BUTTON = "audio=";
        String PASSWORD_BUTTON_TEXT = "Parol";
        String PASSWORD_BUTTON = "password=";

        String FAVORITE_TYPE_BUTTON = "favorite-type=";
        String FAVORITE_VIEW = "fav-view=";
        String FAVORITE_PAGE = "fav-page=";
        String FAVORITE_REMOVE = "fav-remove=";
        String FAVORITE_ADD = "fav-add=";
        String FAVORITE_REMOVE_MESSAGE = "fav-remove-message=";

        String DOWNLOAD_BY_TYPE_BUTTON = "down-by-type=";
        String DOWNLOAD_BY_DATE = "download-by-date=";
        String DATE_PAGE = "date-page=";
        String DELETE_STORAGE = "delete-storage=";

        String ADD_NOTE = "addNote";
        String NOTE_VIEW = "note-view=";
        String DELETE_NOTE = "delete-note=";
        String EDIT_NOTE = "edit-note=";

        String ADD_CHANNEL = "addChannel";
        String DELETE_CHANNEL = "channel-d=";

        String ADD_ADMIN = "addAdmin";
        String DELETE_ADMIN = "admin-d=";

        String CALLBACK_EMPTY = "CALLBACK_EMPTY";

        String BACK_BUTTON_TEXT = "⬅\uFE0F Orqaga qaytish";
        String BUTTON_DELETE = "\uD83D\uDDD1 O'chirish";
        String BUTTON_ADD = "➕ Qo'shish";

        String BUTTON_BOOK_ADD = "➕ Kitob qo'shish";
        String BUTTON_STATISTIC = "\uD83D\uDCCA Statistika";
        String BUTTON_SEND_MESSAGE = "\uD83D\uDCE4 Xabar yuborish";
        String CALL_SEND_MESSAGE = "SEND-MESSAGE";
        String CALL_CHANNEL_RESULT = "channelResult";


        String BUTTON_CHANNEL = "\uD83D\uDCE1 Kannallar";
        String BUTTON_ADMIN = "\uD83D\uDC68\u200D\uD83D\uDD27 Adminlar";

        String TEXT_DOING = "✅ Xabar yuborish kutilmoqda...";

    }

    interface ResponseMessage {
        String ERROR = "ERROR: ";
        String SYSTEM_ERROR = "<b>\uD83D\uDEA8 Tizimda xatolik sodir bo'ldi!</b>";
        String PLEASE_ENTER_ONLY_NUMBER = "Iltimos faqat raqam kiriting!";
        String PLEASE_ENTER_ONLY_VIDEO = "Iltimos faqat kino yuboring";
        String DATA_NOT_EXISTS_IN_SYSTEM = "❌ <b>Ushbu malumot tizimda mavjud emas!</b>";
        String DATA_ALREADY_EXISTS = "❗\uFE0F Ushbu malumot tizimda mavjud";
        String ERROR_SQL_DELETE = "ERROR: DELETE Sql id is not found";
        String ERROR_SQL_SELECT = "ERROR: SELECT Sql id is not found";
        String ERROR_SQL_INSERT = "ERROR: INSERT Sql id is not found";
        String ERROR_SQL_UPDATE = "ERROR: UPDATE Sql id is not found";
    }
}
