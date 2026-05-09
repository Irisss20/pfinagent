package com.tgbot.side.util;

import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class TimeUtil {
    public static <T extends Number> OffsetDateTime convertTime(T unixTime){
        if(unixTime == null){
            throw new IllegalArgumentException("Ошибка передачи Unix-time");
        }
        return Instant.ofEpochSecond(unixTime.longValue())
                .atOffset(ZoneOffset.UTC);

    }
}
