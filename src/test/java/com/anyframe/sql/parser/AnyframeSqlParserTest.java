package com.anyframe.sql.parser;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnyframeSqlParserTest {

    @Test
    void testSqlSanitizer() {
        String raw = "<query id=\"test\">\n<![CDATA[\nSELECT * FROM user WHERE id = :id\n]]>\n</query>";
        String sanitized = SqlSanitizer.sanitize(raw);
        assertEquals("SELECT * FROM user WHERE id = :id", sanitized.trim());
        
        String raw2 = "<statement>\nSELECT * FROM tab\n</statement>";
        assertEquals("SELECT * FROM tab", SqlSanitizer.sanitize(raw2).trim());
    }

    @Test
    void testSqlVariableExtractor() {
        String sql = "SELECT * FROM user WHERE id = :id AND name = :name AND title = ':ignored'";
        List<String> vars = AnyframeSqlParser.extractVariables(sql);
        assertEquals(2, vars.size(), "Variables inside single quotes should be ignored");
        assertTrue(vars.contains("id"));
        assertTrue(vars.contains("name"));
    }

    @Test
    void testSqlVariableBinder_BasicAndStringFormatting() {
        String sql = "SELECT * FROM user WHERE age > :age AND status = :status";
        Map<String, Object> params = new HashMap<>();
        params.put("age", 20);
        params.put("status", "ACTIVE");
        
        String boundSql = AnyframeSqlParser.getBoundSql(sql, params);
        assertEquals("SELECT * FROM user WHERE age > 20 AND status = 'ACTIVE'", boundSql);
    }
    
    @Test
    void testSqlVariableBinder_DotNotation() {
        String sql = "SELECT * FROM user WHERE user_id = :session.userId AND comp_id = :session.compId";
        Map<String, Object> params = new HashMap<>();
        params.put("session.userId", "usr123");
        params.put("session.compId", 100);
        
        String boundSql = AnyframeSqlParser.getBoundSql(sql, params);
        assertEquals("SELECT * FROM user WHERE user_id = 'usr123' AND comp_id = 100", boundSql);
    }
    
    @Test
    void testSqlVariableBinder_LikeClauseConcatenation() {
        String sql = "SELECT * FROM user WHERE name LIKE '%' || :searchName || '%'";
        Map<String, Object> params = new HashMap<>();
        params.put("searchName", "john");
        
        String boundSql = AnyframeSqlParser.getBoundSql(sql, params);
        // The binder will replace :searchName with 'john' resulting in '%' || 'john' || '%'
        assertEquals("SELECT * FROM user WHERE name LIKE '%' || 'john' || '%'", boundSql);
    }
    
    @Test
    void testSqlVariableBinder_AvoidsPartialReplacement() {
        String sql = "SELECT * FROM t WHERE id = :userId AND id2 = :userIdx AND id3 = ::userId";
        Map<String, Object> params = new HashMap<>();
        params.put("userId", 1);
        params.put("userIdx", 2);
        
        String boundSql = AnyframeSqlParser.getBoundSql(sql, params);
        assertEquals("SELECT * FROM t WHERE id = 1 AND id2 = 2 AND id3 = ::userId", boundSql);
    }
}
