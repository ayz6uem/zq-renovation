package com.zq.renovation.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class ProjectNoGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Random RANDOM = new Random();

    public static String generate() {
        String datePart = LocalDateTime.now().format(FORMATTER);
        String randomPart = String.format("%04d", RANDOM.nextInt(10000));
        return "PRJ" + datePart + randomPart;
    }
}
