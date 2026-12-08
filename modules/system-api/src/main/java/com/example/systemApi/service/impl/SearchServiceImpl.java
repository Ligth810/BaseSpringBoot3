package com.example.systemApi.service.impl;

import com.example.api.service.SearchService;
import com.example.common.core.enums.SearchEnum;
import com.example.systemApi.entity.SearchEntity;
import com.example.systemApi.mapper.SearchMapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 搜索历史表(Search)表服务实现类
 *
 * @author 黄家力
 * @since 2026-12-08 21:37:39
 */
@Service
@Transactional
public class SearchServiceImpl implements SearchService {

    @Resource
    private SearchMapper searchMapper;

    @Override
    public void insertSearch(Long userId, String keyword, String menu) {
        if (keyword != null && !keyword.isEmpty()) {
            List<String> keywords = searchMapper.getMySearchKeywords(userId, menu);
            if (!keywords.contains(keyword)) {
                SearchEntity searchEntity = new SearchEntity();
                searchEntity.setUserId(userId);
                searchEntity.setKeyword(keyword);
                searchEntity.setMenu(menu);
                searchMapper.insert(searchEntity);
            }
        }
    }
}