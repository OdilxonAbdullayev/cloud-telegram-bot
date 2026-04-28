package com.example.cloudtelegrambot.entity.user;

public enum UserAction {
    START(false),
    SEND_SAVED_THINGS(false),
    NOTE_MENU(false),
    DOWNLOAD_MENU(false),
    ENTER_PASSWORD(false),


    // ADMIN ACTIONS
    ADD_CHANNEL(true),
    ADD_START_MESSAGE(true),
    ADD_ADMIN(true),
    DELETE_ADMIN(false),
    DELETE_CHANNEL(false),
    ADMIN_MENU(false),
    CHANNEL_MENU(false),
    MENU_STATISTICS(false),
    ENTER_MESSAGE_TO_SEND(true),
    EDIT_NOTE_TITLE(false),
    EDIT_NOTE_CONTENT(false),
    ADD_NOTE_TITLE(false),
    ADD_NOTE_CONTENT(false), FAVORITES_MENU(false);

    private boolean isEnterValue;


    UserAction(boolean isEnterValue) {
        this.isEnterValue = isEnterValue;
    }

    public boolean isEnterValue() {
        return isEnterValue;
    }

    public void setEnterValue(boolean enterValue) {
        isEnterValue = enterValue;
    }
}
