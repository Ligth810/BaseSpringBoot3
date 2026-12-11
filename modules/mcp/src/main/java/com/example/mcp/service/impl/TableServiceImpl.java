package com.example.mcp.service.impl;

import com.example.common.core.domain.R;
import com.example.mcp.service.TableService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.stereotype.Service;
import java.sql.*;
import java.util.*;

@Service
public class TableServiceImpl implements TableService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    @Tool(name = "getTableNames", description = "获取数据库表名列表")
    public R<List<String>> getTableNames() {
        // 获取当前连接的数据库名称
        String sql = "SHOW TABLES";
        return R.ok(jdbcTemplate.queryForList(sql, String.class));
    }

    @Override
    @Tool(name = "getTableCount", description = "获取数据库表数量")
    public R<Integer> getTableCount() {
        String sql = "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE()";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return R.ok(count == null ? 0 : count);
    }

    @Override
    @Tool(name = "getTableInfo", description = "获取数据库表结构信息")
    public R<List<Map<String, Object>>> getTableInfo(String tableName) {
        try {
            // 获取当前连接的数据库名称
            String databaseName = jdbcTemplate.getDataSource().getConnection().getCatalog();
            // 使用DatabaseMetaData获取表结构信息
            DatabaseMetaData metaData = jdbcTemplate.getDataSource().getConnection().getMetaData();
            ResultSet columns = metaData.getColumns(databaseName, null, tableName, null);
            List<Map<String, Object>> columnInfoList = new ArrayList<>();
            while (columns.next()) {
                Map<String, Object> columnInfo = new LinkedHashMap<>();
                // 字段名
                columnInfo.put("columnName", columns.getString("COLUMN_NAME"));
                // 字段类型
                columnInfo.put("dataType", columns.getString("DATA_TYPE"));
                // 字段类型名称
                columnInfo.put("typeName", columns.getString("TYPE_NAME"));
                // 字段长度
                columnInfo.put("columnSize", columns.getInt("COLUMN_SIZE"));
                // 是否可为空
                columnInfo.put("isNullable", columns.getString("IS_NULLABLE"));
                // 默认值
                columnInfo.put("columnDefault", columns.getString("COLUMN_DEF"));
                // 备注
                columnInfo.put("remarks", columns.getString("REMARKS"));
                // 是否自增
                columnInfo.put("isAutoIncrement", columns.getString("IS_AUTOINCREMENT"));
                columnInfoList.add(columnInfo);
            }
            JdbcUtils.closeResultSet(columns);
            return R.ok(columnInfoList);
        } catch (SQLException e) {
            return R.fail("获取表结构信息失败: " + e.getMessage());
        }
    }

    @Override
    @Tool(name = "getTableColumns", description = "获取数据库表字段列表")
    public R<List<String>> getTableColumns(String tableName) {
        try {
            List<Map<String, Object>> allColumns = fetchColumns(tableName);
            List<String> columnNames = new ArrayList<>(allColumns.size());
            for (Map<String, Object> col : allColumns) {
                columnNames.add((String) col.get("columnName"));
            }
            return R.ok(columnNames);
        } catch (SQLException e) {
            return R.fail("获取表字段列表失败: " + e.getMessage());
        }
    }

    @Override
    @Tool(name = "getTableColumnsCount", description = "获取数据库表字段数量")
    public R<Integer> getTableColumnsCount(String tableName) {
        try {
            List<Map<String, Object>> allColumns = fetchColumns(tableName);
            List<String> columnNames = new ArrayList<>(allColumns.size());
            for (Map<String, Object> col : allColumns) {
                columnNames.add((String) col.get("columnName"));
            }
            return R.ok(columnNames.size());
        } catch (SQLException e) {
            return R.fail("获取表字段列表失败: " + e.getMessage());
        }
    }

    @Override
    @Tool(name = "getColumnInfo", description = "获取数据库表字段信息")
    public R<Map<String, Object>> getColumnInfo(String tableName, String columnName) {
        if (columnName == null || columnName.trim().isEmpty()) {
            return R.fail("字段名不能为空");
        }
        try {
            List<Map<String, Object>> allColumns = fetchColumns(tableName);
            for (Map<String, Object> col : allColumns) {
                // 注意：部分数据库字段名大小写敏感，这里用 equalsIgnoreCase 兼容
                if (columnName.equalsIgnoreCase((String) col.get("columnName"))) {
                    return R.ok(col);
                }
            }
            return R.fail("表 [" + tableName + "] 中不存在字段 [" + columnName + "]");
        } catch (SQLException e) {
            return R.fail("获取字段信息失败: " + e.getMessage());
        }
    }

    /**
     * 私有方法：获取指定表的全部列元数据
     */
    private List<Map<String, Object>> fetchColumns(String tableName) throws SQLException {
        List<Map<String, Object>> columnInfoList = new ArrayList<>();
        Connection conn = null;
        ResultSet columns = null;
        try {
            conn = jdbcTemplate.getDataSource().getConnection();
            String databaseName = conn.getCatalog();
            DatabaseMetaData metaData = conn.getMetaData();
            columns = metaData.getColumns(databaseName, null, tableName, null);
            while (columns.next()) {
                Map<String, Object> columnInfo = new LinkedHashMap<>();
                columnInfo.put("columnName", columns.getString("COLUMN_NAME"));
                columnInfo.put("dataType", columns.getString("DATA_TYPE"));
                columnInfo.put("typeName", columns.getString("TYPE_NAME"));
                columnInfo.put("columnSize", columns.getInt("COLUMN_SIZE"));
                columnInfo.put("isNullable", columns.getString("IS_NULLABLE"));
                columnInfo.put("columnDefault", columns.getString("COLUMN_DEF"));
                columnInfo.put("remarks", columns.getString("REMARKS"));
                columnInfo.put("isAutoIncrement", columns.getString("IS_AUTOINCREMENT"));
                columnInfoList.add(columnInfo);
            }
        } finally {
            JdbcUtils.closeResultSet(columns);
            JdbcUtils.closeConnection(conn);
        }
        return columnInfoList;
    }

    @Tool(name = "getDataBySql",description = "使用SQL语句直接获取数据")
    public R<Map<String, Object>> getDataBySql(String sql) {
        try {
            String upperSql = sql.toUpperCase();
            // 必须是SELECT开头
            if (!upperSql.startsWith("SELECT")) {
                return R.fail("查询数据失败: SQL语句必须以SELECT开头");
            }
            // 执行查询
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            // 获取列信息
            List<String> columnNames = new ArrayList<>();
            if (!rows.isEmpty()) {
                columnNames.addAll(rows.get(0).keySet());
            }
            Map<String, Object> result = new LinkedHashMap<>();
            // 返回列名列表
            result.put("columns", columnNames);
            // 返回数据行列表
            result.put("data", rows);
            // 返回总行数
            result.put("totalCount", rows.size());
            return R.ok(result);
        } catch (Exception e) {
            return R.fail("查询数据失败: " + e.getMessage());
        }
    }

    @Tool(name = "executeUpdateBySql",description = "执行SQL（INSERT/UPDATE/DELETE），返回影响的行数")
    public R<Map<String, Object>> executeUpdateBySql(String sql) {
        try {
            String upperSql = sql.toUpperCase();
            // 必须是INSERT、UPDATE、DELETE开头
            if (!upperSql.startsWith("INSERT") && !upperSql.startsWith("UPDATE") && !upperSql.startsWith("DELETE")) {
                return R.fail("执行更新失败: SQL语句必须以INSERT、UPDATE或DELETE开头");
            }
            // 执行更新操作
            int affectedRows = jdbcTemplate.update(sql);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("success", true);
            result.put("affectedRows", affectedRows);
            result.put("message", "执行成功，影响 " + affectedRows + " 行");
            return R.ok(result);
        } catch (Exception e) {
            return R.fail("执行更新失败: " + e.getMessage());
        }
    }
}