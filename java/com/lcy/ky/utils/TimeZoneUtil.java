package com.lcy.ky.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class TimeZoneUtil {

    private static final ZoneId GLOBAL_ZONE = ZoneId.of("Asia/Shanghai"); // 设置全局时区

    public static LocalDateTime now() {
        return LocalDateTime.now(GLOBAL_ZONE);
    }

    public static LocalDateTime convertToGlobal(LocalDateTime localDateTime, ZoneId zoneId) {
        return localDateTime.atZone(zoneId).withZoneSameInstant(GLOBAL_ZONE).toLocalDateTime();
    }

    public static LocalDateTime convertFromGlobal(LocalDateTime localDateTime) {
        return localDateTime.atZone(GLOBAL_ZONE).toLocalDateTime();
    }


}