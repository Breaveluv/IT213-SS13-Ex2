package com.example.ex2.security;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogisticsSecurityValidator {

    private static final Pattern SELECT_PATTERN = Pattern.compile("^\\s*SELECT\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern FORBIDDEN_KEYWORDS = Pattern.compile("\\b(DROP|DELETE|UPDATE|INSERT|ALTER|TRUNCATE)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern LIMIT_PATTERN = Pattern.compile("\\bLIMIT\\s+(\\d+)", Pattern.CASE_INSENSITIVE);

    public static String validateSql(String rawSql) {
        if (rawSql == null || rawSql.isBlank()) {
            throw new SecurityException("SQL query cannot be null or blank");
        }

        String trimmed = rawSql.trim();

        if (trimmed.contains(";") || trimmed.contains("--")) {
            throw new SecurityException("SQL query contains forbidden characters (; or --)");
        }

        if (!SELECT_PATTERN.matcher(trimmed).find()) {
            throw new SecurityException("Only SELECT queries are permitted");
        }

        Matcher forbiddenMatcher = FORBIDDEN_KEYWORDS.matcher(trimmed);
        if (forbiddenMatcher.find()) {
            throw new SecurityException("SQL query contains dangerous keyword: " + forbiddenMatcher.group(1));
        }

        Matcher limitMatcher = LIMIT_PATTERN.matcher(trimmed);
        if (limitMatcher.find()) {
            int limitValue = Integer.parseInt(limitMatcher.group(1));
            if (limitValue > 100) {
                return limitMatcher.replaceFirst("LIMIT 100");
            }
            return trimmed;
        } else {
            return trimmed + " LIMIT 100";
        }
    }

    public static Path sanitizeReportPath(String baseDir, String userFileName) {
        if (baseDir == null || userFileName == null || userFileName.isBlank()) {
            throw new SecurityException("Base directory and file name cannot be null or empty");
        }

        Path basePath = Paths.get(baseDir).toAbsolutePath().normalize();
        Path targetPath = basePath.resolve(userFileName).normalize();

        if (!targetPath.startsWith(basePath)) {
            throw new SecurityException("Path Traversal attack detected: " + userFileName);
        }

        return targetPath;
    }
}
