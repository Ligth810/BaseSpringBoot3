package com.example.systemApi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.core.domain.R;
import com.example.common.satoken.utils.LoginHelper;
import com.example.systemApi.entity.SearchEntity;
import com.example.systemApi.mapper.SearchMapper;
import com.example.systemApi.vo.search.GetUserSearchVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

/**
 * 搜索历史表(Search)表控制层
 *
 * @author 黄家力
 * @since 2026-12-08 21:37:39
 */
@RestController
@RequestMapping("search")
@Tag(name = "搜索历史", description = "搜索历史接口")
public class SearchController {

    @Autowired
    private SearchMapper searchMapper;

    @PostMapping("/deleteSearch")
    @Operation(summary = "删除搜索词")
    @Parameters({
            @Parameter(name = "id", description = "搜索词id", required = true)
    })
    public R<Void> deleteSearch(@Valid @NotNull(message = "搜索词id不能为空") Long id) {
        searchMapper.deleteById(id);
        return R.ok("删除成功");
    }

    @PostMapping("/deleteSearchByIds")
    @Operation(summary = "删除菜单全部搜索词")
    @Parameters({
            @Parameter(name = "menu", description = "菜单", required = true)
    })
    public R<Void> deleteSearchByIds(@Valid @NotBlank(message = "菜单不能为空") String menu) {
        Long userId = LoginHelper.getUserId();
        searchMapper.delete(new LambdaQueryWrapper<SearchEntity>()
                .eq(SearchEntity::getUserId, userId)
                .eq(SearchEntity::getMenu, menu));
        return R.ok("删除成功");
    }


    @PostMapping("/getMySearchList")
    @Operation(summary = "获取菜单用户搜索词列表")
    @Parameters({
            @Parameter(name = "menu", description = "菜单", required = true)
    })
    public R<List<GetUserSearchVo>> getMySearchList(@Valid @NotBlank(message = "菜单不能为空") String menu) {
        Long userId = LoginHelper.getUserId();
        return R.ok(searchMapper.getMySearchList(userId, menu));
    }
}
