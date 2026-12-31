package com.notepersona.config;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** All days are Indian days (IST), no matter where the server or the browser is. */
public final class IndiaTime {

    public static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private IndiaTime() {
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }

    /** The Indian day of a moment. 11:59 PM and 12:01 AM are two different days. */
    public static LocalDate toDay(Instant time) {
        return LocalDate.ofInstant(time, ZONE);
    }

    /** 12:00 AM of a day. */
    public static Instant startOf(LocalDate day) {
        return day.atStartOfDay(ZONE).toInstant();
    }
}
