package com.labtrack.sampletracking.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Business number generator.
 *
 * Generates unique business numbers for orders, specimens,
 * events, alerts, needs, patients, doctors and operators.
 */
public class NumberGenerator {

    /**
     * Timestamp format: yyyyMMddHHmmssSSS
     */
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    /**
     * Private constructor to prevent instantiation.
     */
    private NumberGenerator() {
    }

    /**
     * Generate a business number using prefix, timestamp and random suffix.
     *
     * @param prefix business number prefix
     * @return generated business number
     */
    private static String generateNumber(String prefix) {
        String timestamp = LocalDateTime.now().format(FORMATTER);

        String randomSuffix = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase(Locale.ROOT);

        return prefix + timestamp + randomSuffix;
    }

    /**
     * Generate specimen number.
     *
     * @return specimen number, e.g. SP20261212162345123A1B2C3
     */
    public static String generateSpecimenNo() {
        return generateNumber("SP");
    }

    /**
     * Generate test order number.
     *
     * @return order number
     */
    public static String generateOrderNo() {
        return generateNumber("OR");
    }

    /**
     * Generate specimen event number.
     *
     * @return event number
     */
    public static String generateEventNo() {
        return generateNumber("EV");
    }

    /**
     * Generate alert number.
     *
     * @return alert number
     */
    public static String generateAlertNo() {
        return generateNumber("AL");
    }

    /**
     * Generate need number.
     *
     * @return need number
     */
    public static String generateNeedNo() {
        return generateNumber("ND");
    }

    /**
     * Generate patient number.
     *
     * @return patient number
     */
    public static String generatePatientNo() {
        return generateNumber("PT");
    }

    /**
     * Generate doctor number.
     *
     * @return doctor number
     */
    public static String generateDoctorNo() {
        return generateNumber("DR");
    }

    /**
     * Generate operator number.
     *
     * @return operator number
     */
    public static String generateOperatorNo() {
        return generateNumber("OP");
    }
}
