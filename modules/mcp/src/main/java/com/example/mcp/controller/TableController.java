package com.example.mcp.controller;

import com.example.common.core.domain.R;
import com.example.mcp.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@Validated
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
    @Parameters({
            @Parameter(name = "tableName", description = "表名称", required = true)
    })
    public R<List<Map<String, Object>>> getTableInfo(@Valid @NotBlank(message = "表名称不能为空") String tableName) {
        return tableService.getTableInfo(tableName);
    }

    @PostMapping("/getDataBySql")
    @Operation(summary = "根据SQL查询数据")
    @Parameters({
            @Parameter(name = "sql", description = "SQL语句", required = true)
    })
    public R<Map<String, Object>> getDataBySql(@Valid @NotBlank(message = "SQL语句不能为空") String sql) {
        return tableService.getDataBySql(sql);
    }

    @PostMapping("/executeUpdateBySql")
    @Operation(summary = "根据SQL执行更新操作")
    @Parameters({
            @Parameter(name = "sql", description = "SQL语句", required = true)
    })
    public R<Map<String, Object>> executeUpdateBySql(@Valid @NotBlank(message = "SQL语句不能为空") String sql) {
        return tableService.executeUpdateBySql(sql);
    }
}