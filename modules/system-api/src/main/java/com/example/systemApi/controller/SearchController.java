package com.example.systemApi.controller;

import com.example.api.service.SearchService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 搜索历史表(Search)表控制层
 *
 * @author 黄家力
 * @since 2026-12-08 21:37:39
 */
@RestController
@RequestMapping("search")
@Tag(name = "", description = "")
public class SearchController {

    @Autowired
    private SearchService searchService;

    
}
