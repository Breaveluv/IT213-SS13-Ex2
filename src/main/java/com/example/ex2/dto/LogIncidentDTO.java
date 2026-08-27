package com.example.ex2.dto;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record LogIncidentDTO(
        String timestamp,
        String serviceName,
        String hubCode,
        String trackingCode,
        String maskedCustomer,
        String errorMessage
) {
    private static final Pattern TRACKING_PATTERN = Pattern.compile("^RK-\\d{4}-\\d{3}$");
    private static final Pattern CUSTOMER_PATTERN = Pattern.compile("^\\s*([^(]+?)\\s*\\((?:Phone:\\s*)?(\\d{10})\\)\\s*$");
    private static final Pattern LOG_LINE_PATTERN = Pattern.compile(
            "\\[([^\\]]+)\\]\\s+\\w+\\s+\\[([^\\]]+)\\]\\s+-\\s+(.*?)\\s*Tracking:\\s*([^,]+),\\s*Hub:\\s*([^,]+),(?:\\s*Amount:\\s*\\d+,)?\\s*(?:Reason:\\s*([^,]+),)?\\s*Customer:\\s*(.*)$"
    );

    public LogIncidentDTO {
        if (trackingCode == null || !TRACKING_PATTERN.matcher(trackingCode.trim()).matches()) {
            throw new IllegalArgumentException("Invalid tracking code: " + trackingCode);
        }
    }

    public static String maskCustomer(String rawCustomer) {
        if (rawCustomer == null || rawCustomer.isBlank()) {
            return "";
        }

        Matcher matcher = CUSTOMER_PATTERN.matcher(rawCustomer.trim());
        if (matcher.find()) {
            String fullName = matcher.group(1).trim();
            String phone = matcher.group(2).trim();

            String[] nameParts = fullName.split("\\s+");
            String maskedName;
            if (nameParts.length > 1) {
                maskedName = nameParts[0].charAt(0) + "*** " + nameParts[nameParts.length - 1].charAt(0) + "***";
            } else {
                maskedName = nameParts[0].charAt(0) + "***";
            }

            String maskedPhone = phone.substring(0, 3) + "****" + phone.substring(7);
            return maskedName + " (" + maskedPhone + ")";
        }

        return rawCustomer;
    }

    public static LogIncidentDTO parseRawLog(String rawLog) {
        if (rawLog == null || rawLog.isBlank()) {
            throw new IllegalArgumentException("Log line cannot be empty");
        }

        Matcher matcher = LOG_LINE_PATTERN.matcher(rawLog.trim());
        if (!matcher.find()) {
            throw new IllegalArgumentException("Log line does not match expected format: " + rawLog);
        }

        String timestamp = matcher.group(1).trim();
        String serviceName = matcher.group(2).trim();
        String mainError = matcher.group(3).trim();
        String trackingCode = matcher.group(4).trim();
        String hubCode = matcher.group(5).trim();
        String reason = matcher.group(6);
        String rawCustomer = matcher.group(7).trim();

        String errorMessage = (reason != null && !reason.isBlank())
                ? mainError + " Reason: " + reason.trim()
                : mainError;
        errorMessage = errorMessage.replaceAll("[!,-]+$", "").trim();

        String maskedCustomer = maskCustomer(rawCustomer);

        return new LogIncidentDTO(timestamp, serviceName, hubCode, trackingCode, maskedCustomer, errorMessage);
    }
}
