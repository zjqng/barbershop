package com.barbershop.common.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * 日期工具类
 */
public class DateUtil {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_TIME_COMPACT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FMT);
    }

    public static String formatTime(LocalTime time) {
        return time == null ? "" : time.format(TIME_FMT);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATETIME_FMT);
    }

    public static String formatCompact(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_TIME_COMPACT);
    }

    public static LocalDate parseDate(String dateStr) {
        return dateStr == null || dateStr.isEmpty() ? null : LocalDate.parse(dateStr, DATE_FMT);
    }

    public static LocalTime parseTime(String timeStr) {
        return timeStr == null || timeStr.isEmpty() ? null : LocalTime.parse(timeStr, TIME_FMT);
    }

    public static LocalDateTime parseDateTime(String dateTimeStr) {
        return dateTimeStr == null || dateTimeStr.isEmpty() ? null : LocalDateTime.parse(dateTimeStr, DATETIME_FMT);
    }

    /**
     * 计算预约结束时间
     */
    public static LocalTime calcEndTime(LocalTime startTime, int durationMinutes) {
        return startTime.plusMinutes(durationMinutes);
    }

    /**
     * 获取两个时间之间的分钟数
     */
    public static long minutesBetween(LocalTime start, LocalTime end) {
        return ChronoUnit.MINUTES.between(start, end);
    }
}
