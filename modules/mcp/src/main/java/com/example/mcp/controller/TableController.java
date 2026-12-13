package com.example.mcp.controller;

import com.example.common.core.domain.R;
import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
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

    @PostMapping("/getDataSourceNames")
    @Operation(summary = "获取数据源名称列表")
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<List<String>> getDataSourceNames() {
        return tableService.getDataSourceNames();
    }

    @PostMapping("/getTableNames")
    @Operation(summary = "获取数据库表名称列表")
    @Parameters({
            @Parameter(name = "dsName", description = "数据源名称", required = false)
    })
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<List<String>> getTableNames(String dsName) {
        return tableService.getTableNames(dsName);
    }

    @PostMapping("/getTableNum")
    @Operation(summary = "获取数据库表数量")
    @Parameters({
            @Parameter(name = "dsName", description = "数据源名称", required = false)
    })
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<Integer> getTableNum(String dsName) {
        return tableService.getTableCount(dsName);
    }

    @PostMapping("/getTableInfo")
    @Operation(summary = "获取数据库表结构信息")
    @Parameters({
            @Parameter(name = "dsName", description = "数据源名称", required = true),
            @Parameter(name = "tableName", description = "表名称", required = true)
    })
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<List<Map<String, Object>>> getTableInfo(@Valid @NotBlank(message = "数据源名称不能为空") String dsName,
                                                     @Valid @NotBlank(message = "表名称不能为空") String tableName) {
        return tableService.getTableInfo(dsName,tableName);
    }

    @PostMapping("/getTableColumns")
    @Operation(summary = "获取数据库表字段列表")
    @Parameters({
            @Parameter(name = "dsName", description = "数据源名称", required = true),
            @Parameter(name = "tableName", description = "表名称", required = true)
    })
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<List<String>> getTableColumns(@Valid @NotBlank(message = "数据源名称不能为空") String dsName,
                                           @Valid @NotBlank(message = "表名称不能为空") String tableName) {
        return tableService.getTableColumns(dsName,tableName);
    }

    @PostMapping("/getTableColumnsCount")
    @Operation(summary = "获取数据库表字段数量")
    @Parameters({
            @Parameter(name = "dsName", description = "数据源名称", required = true),
            @Parameter(name = "tableName", description = "表名称", required = true)
    })
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<Integer> getTableColumnsCount(@Valid @NotBlank(message = "数据源名称不能为空") String dsName,
                                           @Valid @NotBlank(message = "表名称不能为空") String tableName) {
        return tableService.getTableColumnsCount(dsName,tableName);
    }

    @PostMapping("/getColumnInfo")
    @Operation(summary = "获取数据库表字段信息")
    @Parameters({
            @Parameter(name = "dsName", description = "数据源名称", required = true),
            @Parameter(name = "tableName", description = "表名称", required = true),
            @Parameter(name = "columnName", description = "字段名称", required = true)
    })
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public R<Map<String, Object>> getColumnInfo(@Valid @NotBlank(message = "数据源名称不能为空") String dsName,
                                                @Valid @NotBlank(message = "表名称不能为空") String tableName,
                                                @Valid @NotBlank(message = "字段名称不能为空") String columnName) {
        return tableService.getColumnInfo(dsName,tableName, columnName);
    }

    @PostMapping("/getDataBySql")
    @Operation(summary = "根据SQL查询数据")
    @Parameters({
            @Parameter(name = "dsName", description = "数据源名称", required = true),
            @Parameter(name = "sql", description = "SQL语句", required = true)
    })
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO,isSaveResponseData = false)
    public R<Map<String, Object>> getDataBySql(@Valid @NotBlank(message = "数据源名称不能为空") String dsName,
                                               @Valid @NotBlank(message = "SQL语句不能为空") String sql) {
        return tableService.getDataBySql(dsName,sql);
    }

    @PostMapping("/executeUpdateBySql")
    @Operation(summary = "根据SQL执行更新操作")
    @Parameters({
            @Parameter(name = "dsName", description = "数据源名称", required = true),
            @Parameter(name = "sql", description = "SQL语句", required = true)
    })
    @Log(title = "mcp接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.WARN)
    public R<Map<String, Object>> executeUpdateBySql(@Valid @NotBlank(message = "数据源名称不能为空") String dsName,
                                                     @Valid @NotBlank(message = "SQL语句不能为空") String sql) {
        return tableService.executeUpdateBySql(dsName,sql);
    }
}