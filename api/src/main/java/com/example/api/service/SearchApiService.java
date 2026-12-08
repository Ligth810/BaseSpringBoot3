package com.example.api.service;

import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SearchApiService {

    @Resource
    private SearchService searchService;

    /**
     * @description 插入搜索记录
     * @author 黄家力
     * @date 2026/12/08 21:47
     * @param userId 用户id
     * @param keyword 搜索关键词
     * @param menu 搜索菜单
     * @return void
     */
    @Async
    public void insertSearch(Long userId, String keyword, String menu) {
        searchService.insertSearch(userId, keyword, menu);
    }
}
