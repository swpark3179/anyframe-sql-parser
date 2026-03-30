package com.anyframe.sql.parser;

public class SqlSanitizer {

    public static String sanitize(String rawSql) {
        if (rawSql == null) {
            return null;
        }
        String sanitized = rawSql;
        
        // Remove <query> and </query> tags entirely, accommodating attributes
        sanitized = sanitized.replaceAll("(?i)<query[^>]*>", "");
        sanitized = sanitized.replaceAll("(?i)</query>", "");
        
        // Remove <statement> and </statement> tags entirely
        sanitized = sanitized.replaceAll("(?i)<statement[^>]*>", "");
        sanitized = sanitized.replaceAll("(?i)</statement>", "");
        
        // Remove CDATA declarations
        sanitized = sanitized.replaceAll("<!\\[CDATA\\[", "");
        sanitized = sanitized.replaceAll("\\]\\]>", "");
        
        return sanitized.trim();
    }
}
