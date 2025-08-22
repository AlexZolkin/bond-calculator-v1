package com.oz.bc_service.utils;

import java.time.LocalDate;

public class TimeUtils {

    public static boolean isBeforeOrEqual(LocalDate date1, LocalDate date2) {
        return !date1.isAfter(date2);
    }

    public static boolean isAfterOrEqual(LocalDate date1, LocalDate date2) {
        return !date1.isBefore(date2);
    }
}
