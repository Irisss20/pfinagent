package com.tgbot.side.config;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class EncryptionConfig {
    @Value("${SECRET_KEY}")
    private String secret;




    @Bean
    public SecretKey secretKey(){
        byte[] key = decode(secret);
        return new SecretKeySpec(key, "AES");
    }

    public static String encode(byte[] data) { return Base64.getEncoder().encodeToString(data);}
    public static byte[] decode(String data) { return Base64.getDecoder().decode(data); }
}
