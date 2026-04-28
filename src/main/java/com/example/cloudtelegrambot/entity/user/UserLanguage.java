package com.example.cloudtelegrambot.entity.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserLanguage {
    UZ("uz"),
    EN("en"),
    RU("ru"),
    UK("uk");

    private final String lang;

    public static UserLanguage fromLang(String lang) {
        for (UserLanguage language : values()) {
            if (language.getLang().equalsIgnoreCase(lang)) {
                return language;
            }
        }
        return null;
    }
}
