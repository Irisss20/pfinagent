package com.tgbot.side.util;

import org.springframework.stereotype.Component;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import static com.tgbot.side.config.EncryptionConfig.decode;
import static com.tgbot.side.config.EncryptionConfig.encode;

@Component
public class EncryptionUtil {
    private final SecretKey secretKey;


    public EncryptionUtil(SecretKey secretKey) {
        this.secretKey = secretKey;
    }


    public String encrypt(String message) throws Exception{
        byte[] messageByte =  message.getBytes();
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        Cipher encrypt = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcm= new GCMParameterSpec(128, iv);
        encrypt.init(1,secretKey, gcm);
        byte[] encryptBytes = encrypt.doFinal(messageByte);
        ByteBuffer bb = ByteBuffer.allocate(iv.length + encryptBytes.length);
        bb.put(iv); // Упаковываем в начало
        bb.put(encryptBytes);
        return encode(bb.array());
    }

    public String decrypt(String encryptedMessage) throws Exception {
        byte[] encryptedInventory = decode(encryptedMessage);
        ByteBuffer bb = ByteBuffer.wrap(encryptedInventory); // Достаем IV (первые 12 байт)
        byte[] iv = new byte[12];
        bb.get(iv);
        byte[] cipherText = new byte[bb.remaining()];
        bb.get(cipherText);
        Cipher decrypt = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcm = new GCMParameterSpec(128, iv);
        decrypt.init(Cipher.DECRYPT_MODE, secretKey, gcm);
        byte[] plainText = decrypt.doFinal(cipherText);
        return new String(plainText, StandardCharsets.UTF_8);
    }


}
