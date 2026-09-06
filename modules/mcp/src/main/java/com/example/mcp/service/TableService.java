package com.example.mcp.service;

import com.example.common.core.domain.R;
import java.util.List;
import java.util.Map;

public interface TableService {

    /**
    *@Description 获取数据库中所有表的名称
    *@author 黄家力
    *@date 2026/1/14 15:55
    *@return List<String>
    */
    R<List<String>> getTableNames();

    /**
    *@Description 获取数据库表结构信息
    *@author 黄家力
    *@param tableName
    *@date 2026/1/14 15:55
    *@return List<Map<String, Object>>
    */
    R<List<Map<String, Object>>> getTableInfo(String tableName);

    /**
     *@Description 使用SQL语句直接获取数据
     *@param sql
     *@author 黄家力
     *@date 2026/1/14 16:00
     *@return Map<String, Object>
     */
    R<Map<String, Object>> getDataBySql(String sql);

    /**
     *@Description 执行SQL更新操作（INSERT/UPDATE/DELETE），返回影响的行数
     *@param sql
     *@author 黄家力
     *@date 2026/1/14 16:00
     *@return Map<String, Object>
     */
    R<Map<String, Object>> executeUpdateBySql(String sql);
}