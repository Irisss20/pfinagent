package com.tgbot.side.util;

import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.format.DateTimeFormatter;

public class TimeUtil {
    public static <T extends Number> OffsetDateTime convertTimeToOffsetDateTime(T unixTime){
        if(unixTime == null){
            throw new IllegalArgumentException("Ошибка передачи Unix-time");
        }
        return Instant.ofEpochSecond(unixTime.longValue())
                .atOffset(ZoneOffset.UTC);

    }

    public static String convertToFormattedTime(OffsetDateTime dateTime, String gmt) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Ошибка передачи даты");
        }

        OffsetDateTime shiftedDateTime = dateTime.atZoneSameInstant(ZoneId.of(gmt)).toOffsetDateTime();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return shiftedDateTime.format(formatter);
    }
}
