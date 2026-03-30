package com.anyframe.sql.parser;

import java.util.List;
import java.util.Map;

public class AnyframeSqlParser {

    /**
     * Extracts named variables utilized inside a query properly (e.g., :param).
     * Automatically strips <query> and <statement> formatting first.
     */
    public static List<String> extractVariables(String rawSql) {
        String sanitized = SqlSanitizer.sanitize(rawSql);
        return SqlVariableExtractor.extract(sanitized);
    }
    
    /**
     * Replaces variable references mapping keys to explicitly formulated literal arguments.
     * Automatically strips <query> and <statement> formatting first.
     */
    public static String getBoundSql(String rawSql, Map<String, Object> params) {
        String sanitized = SqlSanitizer.sanitize(rawSql);
        return SqlVariableBinder.bind(sanitized, params);
    }

}
