package com.example.mcp.service.impl;

import com.example.mcp.service.TableService;
import jakarta.annotation.Resource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TableServiceImpl implements TableService {

    @Resource
    private DataSource dataSource;

    @Override
    @Tool(name = "getTableNames", description = "获取数据库中所有表的名称")
    public List<String> getTableNames() {
        List<String> tableNames = new ArrayList<>();

        String query = """
            SELECT TABLE_NAME
            FROM INFORMATION_SCHEMA.TABLES
            WHERE TABLE_SCHEMA = ?
            ORDER BY TABLE_NAME
            """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            String databaseName = connection.getCatalog();
            statement.setString(1, databaseName);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                String tableName = resultSet.getString("TABLE_NAME");
                tableNames.add(tableName);
            }
        } catch (Exception e) {
            throw new RuntimeException("获取表名列表失败: " + e.getMessage(), e);
        }
        return tableNames;
    }

    @Override
    @Tool(name = "getTableInfo", description = "获取数据库表结构信息")
    public List<Map<String, Object>> getTableInfo(String tableName) {
        List<Map<String, Object>> schemaList = new ArrayList<>();
        String query;
        if (tableName != null && !tableName.trim().isEmpty()) {
            query = """
                SELECT
                    TABLE_NAME,
                    COLUMN_NAME,
                    DATA_TYPE,
                    CHARACTER_MAXIMUM_LENGTH,
                    IS_NULLABLE,
                    COLUMN_KEY,
                    COLUMN_COMMENT
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?
                ORDER BY TABLE_NAME, ORDINAL_POSITION
                """;
        } else {
            query = """
                SELECT
                    TABLE_NAME,
                    COLUMN_NAME,
                    DATA_TYPE,
                    CHARACTER_MAXIMUM_LENGTH,
                    IS_NULLABLE,
                    COLUMN_KEY,
                    COLUMN_COMMENT
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = ?
                ORDER BY TABLE_NAME, ORDINAL_POSITION
                """;
        }
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            String databaseName = connection.getCatalog();
            statement.setString(1, databaseName);
            if (tableName != null && !tableName.trim().isEmpty()) {
                statement.setString(2, tableName);
            }
            ResultSet resultSet = statement.executeQuery();
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            while (resultSet.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = resultSet.getObject(i);
                    row.put(columnName, value);
                }
                schemaList.add(row);
            }
        } catch (Exception e) {
            throw new RuntimeException("获取数据库结构失败: " + e.getMessage(), e);
        }
        return schemaList;
    }

    @Tool(name = "getDataBySql",description = "使用SQL语句直接获取数据")
    public Map<String, Object> getDataBySql(String sql) {
        // 输入验证
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL语句不能为空");
        }
        String trimmedSql = sql.trim();
        // 安全检查：只允许SELECT查询
        if (!isSafeQuery(trimmedSql)) {
            throw new SecurityException("只允许执行SELECT查询语句");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(trimmedSql)) {
            // 获取结果集元数据
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            // 获取列名
            List<String> columnNames = new ArrayList<>();
            for (int i = 1; i <= columnCount; i++) {
                columnNames.add(metaData.getColumnName(i));
            }
            // 遍历结果集
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = rs.getObject(i);
                    row.put(columnName, value);
                }
                rows.add(row);
            }
            // 构建返回结果
            result.put("success", true);
            result.put("columns", columnNames);
            result.put("data", rows);
            result.put("rowCount", rows.size());
            result.put("message", "查询成功，返回 " + rows.size() + " 条记录");
        } catch (SQLException e) {
            result.put("success", false);
            result.put("error", "SQL执行失败: " + e.getMessage());
            result.put("data", new ArrayList<>());
            result.put("rowCount", 0);
        }
        return result;
    }

    @Tool(name = "executeUpdateBySql",description = "执行SQL（INSERT/UPDATE/DELETE），返回影响的行数")
    public Map<String, Object> executeUpdateBySql(String sql) {
        // 输入验证
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL语句不能为空");
        }
        String trimmedSql = sql.trim();
        // 安全检查：只允许特定的更新操作
        if (!isSafeUpdate(trimmedSql)) {
            throw new SecurityException("只允许执行INSERT、UPDATE、DELETE语句");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            int affectedRows = stmt.executeUpdate(trimmedSql);
            result.put("success", true);
            result.put("affectedRows", affectedRows);
            result.put("message", "操作成功，影响行数: " + affectedRows);
        } catch (SQLException e) {
            result.put("success", false);
            result.put("error", "SQL执行失败: " + e.getMessage());
            result.put("affectedRows", 0);
        }
        return result;
    }

    /**
     * 检查是否为安全的查询语句
     */
    private boolean isSafeQuery(String sql) {
        String upperSql = sql.toUpperCase();
        // 必须是SELECT开头
        if (!upperSql.startsWith("SELECT")) {
            return false;
        }
        // 检查是否包含危险操作
        String[] dangerousKeywords = {
                "DROP", "TRUNCATE", "ALTER", "CREATE",
                "EXEC", "EXECUTE", "SHUTDOWN", "GRANT",
                "REVOKE", "MERGE", "CALL", "DESCRIBE"
        };
        for (String keyword : dangerousKeywords) {
            if (upperSql.contains(keyword + " ") || upperSql.contains(keyword + "(")) {
                return false;
            }
        }
        return true;
    }

    /**
     * 检查是否为安全的更新语句
     */
    private boolean isSafeUpdate(String sql) {
        String upperSql = sql.toUpperCase();

        // 必须是INSERT、UPDATE、DELETE开头
        if (!upperSql.startsWith("INSERT") &&
                !upperSql.startsWith("UPDATE") &&
                !upperSql.startsWith("DELETE")) {
            return false;
        }
        // 检查是否包含危险操作
        String[] dangerousKeywords = {
                "DROP", "TRUNCATE", "ALTER", "CREATE",
                "EXEC", "EXECUTE", "SHUTDOWN"
        };
        for (String keyword : dangerousKeywords) {
            if (upperSql.contains(keyword + " ") || upperSql.contains(keyword + "(")) {
                return false;
            }
        }
        return true;
    }
}