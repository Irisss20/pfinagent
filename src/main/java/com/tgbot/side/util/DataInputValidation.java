package com.tgbot.side.util;

import org.springframework.stereotype.Component;


public class DataInputValidation {

    public static boolean isOnlyLetters(String str) {
        return str.matches("^[а-яА-Яa-zA-Z\\s]+$"); // только кириллица, латиница и пробелы
    }

    public static boolean isEmail(String str) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return str.matches(emailRegex);
    }

}
