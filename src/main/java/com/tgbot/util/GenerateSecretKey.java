package com.tgbot.util;


import jakarta.persistence.GeneratedValue;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.util.Base64;

public class GenerateSecretKey {
    public static SecretKey key;

    public static void create() throws Exception{
        KeyGenerator kkey = KeyGenerator.getInstance("AES");
        kkey.init(256);
        key = kkey.generateKey();
    }

    public static void main(String[] args) throws Exception {
        GenerateSecretKey.create();
        System.out.println(key);

        byte[] raw = key.getEncoded();
        String string = Base64.getEncoder().encodeToString(raw);
        System.out.println(string);
    }
}
