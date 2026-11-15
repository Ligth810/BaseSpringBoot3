package com.example.baseData.service.impl;

import com.example.baseData.mapper.BaseRegionMapper;
import com.example.baseData.service.BaseRegionService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;

/**
 * (BaseRegion)表服务实现类
 *
 * @author 黄家力
 * @since 2026-11-15 23:46:53
 */
@Service
@Transactional
public class BaseRegionServiceImpl implements BaseRegionService {

    @Resource
    private BaseRegionMapper baseRegionMapper;

    
}
