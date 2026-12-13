package com.example.mcp.service;

import com.example.common.core.domain.R;
import java.util.List;
import java.util.Map;

public interface TableService {

    /**
     * @description 获取数据源名称列表
     * @author 黄家力
     * @date 2026/1/14 15:55
     * @return List<String>
     */
    R<List<String>> getDataSourceNames();

    /**
    *@Description 获取数据库中所有表的名称
    *@author 黄家力
    *@date 2026/1/14 15:55
    *@return List<String>
    */
    R<List<String>> getTableNames(String dsName);

    /**
     * @description 获取数据库中所有表的数量
     * @author 黄家力
     * @date 2026/1/14 15:55
     * @return Integer
     */
    R<Integer> getTableCount(String dsName);

    /**
    *@Description 获取数据库表结构信息
    *@author 黄家力
    *@param tableName
    *@date 2026/1/14 15:55
    *@return List<Map<String, Object>>
    */
    R<List<Map<String, Object>>> getTableInfo(String dsName,String tableName);

    /**
     * @description 获取数据库表字段列表
     * @author 黄家力
     * @date 2026/12/11 17:43
     * @param tableName
     * @return List<String>
     */
    R<List<String>> getTableColumns(String dsName,String tableName);

     /**
     * @description 获取数据库表字段数量
     * @author 黄家力
     * @date 2026/12/11 17:43
     * @param tableName
     * @return Integer
     */
    R<Integer> getTableColumnsCount(String dsName,String tableName);

    /**
     * @description 获取数据库表字段信息
     * @author 黄家力
     * @date 2026/12/11 17:43
     * @param tableName
     * @param columnName
     * @return Map<String, Object>
     */
    R<Map<String, Object>> getColumnInfo(String dsName,String tableName, String columnName);

    /**
     *@Description 使用SQL语句直接获取数据
     *@param dsName 数据源名称
     *@param sql sql语句
     *@author 黄家力
     *@date 2026/1/14 16:00
     *@return Map<String, Object>
     */
    R<Map<String, Object>> getDataBySql(String dsName,String sql);

    /**
     *@Description 执行SQL更新操作（INSERT/UPDATE/DELETE），返回影响的行数
     *@param dsName 数据源名称
     *@param sql sql语句
     *@author 黄家力
     *@date 2026/1/14 16:00
     *@return Map<String, Object>
     */
    R<Map<String, Object>> executeUpdateBySql(String dsName,String sql);
}