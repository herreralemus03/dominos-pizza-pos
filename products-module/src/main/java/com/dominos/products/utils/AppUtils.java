package com.dominos.products.utils;

import org.springframework.data.domain.Sort;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class AppUtils {

    private static final Pattern DATE_PATTERN = Pattern.compile(
            "(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2})|(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2})"
    );

    public static Date getCurrentDate() {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("America/El_Salvador"));
        return Date.from(now.toInstant());
    }

    public static Sort parseSort(String[] sortParams) {
        if (sortParams == null || sortParams.length == 0 || sortParams.length % 2 != 0) {
            return Sort.unsorted();
        }
        String input = Arrays.stream(sortParams).collect(Collectors.joining(","));

        Pattern pattern = Pattern.compile("(\\w+),(asc|desc)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(input);

        List<Sort.Order> orders = new ArrayList<>();

        while (matcher.find()) {
            String field = matcher.group(1);
            Sort.Direction direction = Sort.Direction.fromString(matcher.group(2));
            orders.add(new Sort.Order(direction, field));
        }

        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }

    public static String parseDateToString(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy/MM/dd HH:mm");
        return formatter.format(date);
    }

    public static LocalDate formatStringToLocalDate(String dateString) {
        return LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static Date parseStringToDate(String date) {
        if (date == null || date.isEmpty()) {
            return null;
        }
        Matcher matcher = DATE_PATTERN.matcher(date);
        if (matcher.find()) {
            String matchedDate = matcher.group();

            try {
                matchedDate = matchedDate.replace("T", " ");
                return Timestamp.valueOf(matchedDate);
            } catch (IllegalArgumentException e) {
                try {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                    return dateFormat.parse(matchedDate);
                } catch (ParseException ex) {
                    System.err.println("Error parsing date: " + ex.getMessage());
                }
            }
        }
        return null;
    }

    public static String formatTime(LocalTime time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return time.format(formatter);
    }
}
