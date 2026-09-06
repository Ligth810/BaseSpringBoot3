package com.example.mcp.controller;

import com.example.common.core.domain.R;
import com.example.mcp.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mcp")
@Tag(name = "mcp接口")
public class TableController {

    @Autowired
    private TableService tableService;

    @PostMapping("/getTableNames")
    @Operation(summary = "获取数据库表名称列表")
    public R<List<String>> getTableNames() {
        return tableService.getTableNames();
    }

    @PostMapping("/getTableInfo")
    @Operation(summary = "获取数据库表结构信息")
    public R<List<Map<String, Object>>> getTableInfo(@RequestParam(value = "tableName", required = false) String tableName) {
        return tableService.getTableInfo(tableName);
    }

    @PostMapping("/getDataBySql")
    @Operation(summary = "根据SQL查询数据")
    public R<Map<String, Object>> getDataBySql(@RequestParam(value = "sql") String sql) {
        return tableService.getDataBySql(sql);
    }

    @PostMapping("/executeUpdateBySql")
    @Operation(summary = "根据SQL执行更新操作")
    public R<Map<String, Object>> executeUpdateBySql(@RequestParam(value = "sql") String sql) {
        return tableService.executeUpdateBySql(sql);
    }
}