package com.example.api.service;

import java.util.List;

/**
 * 搜索历史表(Search)表服务接口
 *
 * @author 黄家力
 * @since 2026-12-08 21:37:39
 */
public interface SearchService {

    /**
     * @description 插入搜索记录
     * @author 黄家力
     * @date 2026/12/08 21:47
     * @param userId 用户id
     * @return List<GetUserSearchVo>
     */
    void insertSearch(Long userId, String keyword, String menu);

}
