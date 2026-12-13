package com.example.mcp.service.impl;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.example.common.core.domain.R;
import com.example.mcp.service.TableService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.JdbcUtils;
import org.springframework.stereotype.Service;
import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@Service
public class TableServiceImpl implements TableService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @Override
    @Tool(name = "getDataSourceNames", description = "获取数据源名称列表")
    public R<List<String>> getDataSourceNames() {
        DynamicRoutingDataSource ds = (DynamicRoutingDataSource) dataSource;
        // 返回的就是你在 yaml 里配置的所有数据源名称（如 master, slave_1 等）
        return R.ok(new ArrayList<>(ds.getDataSources().keySet()));
    }

    @Override
    @Tool(name = "getTableNames", description = "获取数据库表名列表")
    public R<List<String>> getTableNames(String dsName) { // 增加数据源名称参数
        try {
            if (dsName == null || dsName.isEmpty() || dsName.equals("master")) {
                // 获取当前连接的数据库名称
                String sql = "SHOW TABLES";
                return R.ok(jdbcTemplate.queryForList(sql, String.class));
            }
            // 1. 手动切换到指定数据源
            // 注意：这里用 push 压栈，配合下面的 poll 出栈，确保线程安全
            DynamicDataSourceContextHolder.push(dsName);
            // 2. 执行查询，此时 jdbcTemplate 会从 dsName 对应的连接池获取连接
            String sql = "SELECT tablename FROM pg_tables WHERE schemaname = 'public'";
            List<String> tables = jdbcTemplate.queryForList(sql, String.class);
            return R.ok(tables);
        } catch (Exception e) {
            // 处理数据源不存在或查询失败的情况
            return R.fail("查询表名失败: " + e.getMessage());
        } finally {
            // 3. 关键：无论成功失败，都必须清空当前线程的数据源上下文
            // 否则线程复用会导致后续请求误用这个数据源
            DynamicDataSourceContextHolder.poll();
        }
    }

    @Override
    @Tool(name = "getTableCount", description = "获取数据库表数量")
    public R<Integer> getTableCount(String dsName) {
        boolean pushed = false;
        try {
            String sql;
            if (dsName == null || dsName.isEmpty() || dsName.equals("master")) {
                sql = "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE()";
            } else {
                DynamicDataSourceContextHolder.push(dsName);
                pushed = true;
                sql = "SELECT COUNT(*) FROM information_schema.tables " +
                        "WHERE table_schema NOT IN ('pg_catalog', 'information_schema') " +
                        "AND table_type = 'BASE TABLE'";
            }
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            return R.ok(count == null ? 0 : count);
        } catch (Exception e) {
            return R.fail("查询表数量失败: " + e.getMessage());
        } finally {
            if (pushed) {
                DynamicDataSourceContextHolder.poll();
            }
        }
    }

    @Override
    @Tool(name = "getTableInfo", description = "获取数据库表结构信息")
    public R<List<Map<String, Object>>> getTableInfo(String dsName, String tableName) {
        try {
            return R.ok(withDataSource(dsName, () -> fetchColumns(dsName, tableName)));
        } catch (Exception e) {
            return R.fail("获取表结构信息失败: " + e.getMessage());
        }
    }

    @Override
    @Tool(name = "getTableColumns", description = "获取数据库表字段列表")
    public R<List<String>> getTableColumns(String dsName, String tableName) {
        try {
            List<Map<String, Object>> allColumns = withDataSource(dsName, () -> fetchColumns(dsName, tableName));
            List<String> columnNames = new ArrayList<>(allColumns.size());
            for (Map<String, Object> col : allColumns) {
                columnNames.add((String) col.get("columnName"));
            }
            return R.ok(columnNames);
        } catch (Exception e) {
            return R.fail("获取表字段列表失败: " + e.getMessage());
        }
    }

    @Override
    @Tool(name = "getTableColumnsCount", description = "获取数据库表字段数量")
    public R<Integer> getTableColumnsCount(String dsName, String tableName) {
        try {
            List<Map<String, Object>> allColumns = withDataSource(dsName, () -> fetchColumns(dsName, tableName));
            return R.ok(allColumns.size());
        } catch (Exception e) {
            return R.fail("获取表字段数量失败: " + e.getMessage());
        }
    }

    @Override
    @Tool(name = "getColumnInfo", description = "获取数据库表字段信息")
    public R<Map<String, Object>> getColumnInfo(String dsName, String tableName, String columnName) {
        if (columnName == null || columnName.trim().isEmpty()) {
            return R.fail("字段名不能为空");
        }
        try {
            List<Map<String, Object>> allColumns = withDataSource(dsName, () -> fetchColumns(dsName, tableName));
            for (Map<String, Object> col : allColumns) {
                if (columnName.equalsIgnoreCase((String) col.get("columnName"))) {
                    return R.ok(col);
                }
            }
            return R.fail("表 [" + tableName + "] 中不存在字段 [" + columnName + "]");
        } catch (Exception e) {
            return R.fail("获取字段信息失败: " + e.getMessage());
        }
    }

    private <T> T withDataSource(String dsName, java.util.concurrent.Callable<T> action) throws Exception {
        boolean pushed = false;
        try {
            if (!(dsName == null || dsName.isEmpty() || "master".equals(dsName))) {
                DynamicDataSourceContextHolder.push(dsName);
                pushed = true;
            }
            return action.call();
        } finally {
            if (pushed) {
                DynamicDataSourceContextHolder.poll();
            }
        }
    }

    private List<Map<String, Object>> fetchColumns(String dsName, String tableName) throws SQLException {
        List<Map<String, Object>> columnInfoList = new ArrayList<>();
        Connection conn = null;
        ResultSet columns = null;
        try {
            conn = jdbcTemplate.getDataSource().getConnection();
            DatabaseMetaData metaData = conn.getMetaData();
            String catalog = null;
            String schema = null;
            if (dsName == null || dsName.isEmpty() || "master".equals(dsName)) {
                catalog = conn.getCatalog();
            } else {
                schema = "public";
            }
            columns = metaData.getColumns(catalog, schema, tableName, null);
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

    @Override
    @Tool(name = "getDataBySql", description = "使用SQL语句直接获取数据")
    public R<Map<String, Object>> getDataBySql(String dsName, String sql) {
        try {
            String upperSql = sql.toUpperCase();
            // 必须是SELECT开头
            if (!upperSql.startsWith("SELECT")) {
                return R.fail("查询数据失败: SQL语句必须以SELECT开头");
            }
            List<Map<String, Object>> rows = withDataSource(dsName, () -> jdbcTemplate.queryForList(sql));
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

    @Override
    @Tool(name = "executeUpdateBySql", description = "执行SQL（INSERT/UPDATE/DELETE），返回影响的行数")
    public R<Map<String, Object>> executeUpdateBySql(String dsName, String sql) {
        try {
            String upperSql = sql.toUpperCase();
            // 必须是INSERT、UPDATE、DELETE开头
            if (!upperSql.startsWith("INSERT") && !upperSql.startsWith("UPDATE") && !upperSql.startsWith("DELETE")) {
                return R.fail("执行更新失败: SQL语句必须以INSERT、UPDATE或DELETE开头");
            }
            int affectedRows = withDataSource(dsName, () -> jdbcTemplate.update(sql));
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