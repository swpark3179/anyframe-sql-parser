package com.anyframe.sql.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SqlVariableBinder {

    public static String bind(String sql, Map<String, Object> params) {
        if (sql == null || params == null) {
            return sql;
        }

        String result = sql;
        
        // Sort keys by length descending to prevent partial replacements 
        // Example: matching :userId exactly before :user
        List<String> keys = new ArrayList<>(params.keySet());
        keys.sort((a, b) -> Integer.compare(b.length(), a.length()));
        
        for (String key : keys) {
            Object value = params.get(key);
            String replacement = formatValue(value);
            
            // Match :key. Use (?<!:) to ignore ::key (e.g. Postgres cast)
            // Use (?![\\w\\.]) to prevent matching :keyPart from :key
            String regex = "(?<!:):" + Pattern.quote(key) + "(?![\\w\\.])";
            
            result = replaceOutsideQuotes(result, regex, replacement);
        }
        
        return result;
    }
    
    // Safely replaces the variable only if it's not inside a single-quoted string literal.
    private static String replaceOutsideQuotes(String sql, String regex, String replacement) {
        StringBuilder sb = new StringBuilder();
        // Split by single quote to isolate sections inside and outside quotes
        // Even indices (0, 2, 4 ...) are outside quotes. Odd indices are inside quotes.
        String[] parts = sql.split("'", -1);
        
        Pattern pattern = Pattern.compile(regex);
        String quotedReplacement = Matcher.quoteReplacement(replacement);
        
        for (int i = 0; i < parts.length; i++) {
            if (i % 2 == 0) { // Outside quotes
                parts[i] = pattern.matcher(parts[i]).replaceAll(quotedReplacement);
            }
            sb.append(parts[i]);
            // Re-append the split token
            if (i < parts.length - 1) {
                sb.append("'");
            }
        }
        return sb.toString();
    }
    
    private static String formatValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof String) {
            // Strings are wrapped in single quotes so SQL treats them correctly
            return "'" + value.toString() + "'";
        }
        // Booleans, Numbers etc. are written as-is
        return value.toString();
    }
}
