package com.anyframe.sql.parser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.ToNumberPolicy;
import com.google.gson.reflect.TypeToken;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        try (Reader reader = new InputStreamReader(System.in, StandardCharsets.UTF_8)) {
            Gson gson = new GsonBuilder()
                    .setObjectToNumberStrategy(ToNumberPolicy.LONG_OR_DOUBLE)
                    .create();
            
            Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> input = gson.fromJson(reader, mapType);

            if (input == null || !input.containsKey("action") || !input.containsKey("sql")) {
                emitError("Missing 'action' or 'sql' in input.");
                return;
            }

            String action = (String) input.get("action");
            String sql = (String) input.get("sql");
            Map<String, Object> response = new HashMap<>();

            if ("extract".equals(action)) {
                List<String> vars = AnyframeSqlParser.extractVariables(sql);
                response.put("result", vars);
                System.out.println(gson.toJson(response));
            } else if ("bind".equals(action)) {
                @SuppressWarnings("unchecked")
                Map<String, Object> params = (Map<String, Object>) input.get("params");
                if (params == null) {
                    params = new HashMap<>();
                }
                String boundSql = AnyframeSqlParser.getBoundSql(sql, params);
                response.put("result", boundSql);
                System.out.println(gson.toJson(response));
            } else {
                emitError("Unknown action: " + action);
            }
        } catch (Exception e) {
            emitError(e.getMessage());
        }
    }

    private static void emitError(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("error", message);
        System.out.println(new Gson().toJson(error));
    }
}
