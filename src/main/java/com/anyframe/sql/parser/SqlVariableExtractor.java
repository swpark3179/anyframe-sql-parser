package com.anyframe.sql.parser;

import org.springframework.jdbc.core.namedparam.NamedParameterUtils;
import org.springframework.jdbc.core.namedparam.ParsedSql;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SqlVariableExtractor {

    @SuppressWarnings("unchecked")
    public static List<String> extract(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return new ArrayList<>();
        }
        ParsedSql parsedSql = NamedParameterUtils.parseSqlStatement(sql);
        
        try {
            Field field = parsedSql.getClass().getDeclaredField("parameterNames");
            field.setAccessible(true);
            List<String> paramNames = (List<String>) field.get(parsedSql);
            
            Set<String> uniqueNames = new LinkedHashSet<>();
            if (paramNames != null) {
                uniqueNames.addAll(paramNames);
            }
            return new ArrayList<>(uniqueNames);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract variable names using NamedParameterUtils reflection", e);
        }
    }
}
