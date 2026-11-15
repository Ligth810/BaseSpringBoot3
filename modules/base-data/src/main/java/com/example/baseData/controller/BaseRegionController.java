package com.example.baseData.controller;

import com.example.baseData.entity.BaseRegionEntity;
import com.example.baseData.service.BaseRegionService;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * (BaseRegion)表控制层
 *
 * @author 黄家力
 * @since 2026-11-15 23:46:48
 */
@RestController
@RequestMapping("baseRegion")
@Tag(name = "区域数据", description = "区域数据接口")
public class BaseRegionController {

    @Autowired
    private BaseRegionService baseRegionService;

    
}
