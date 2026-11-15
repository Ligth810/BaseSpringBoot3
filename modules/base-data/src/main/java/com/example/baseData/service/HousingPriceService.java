package com.example.baseData.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.baseData.bo.GetFjPageListBo;
import com.example.baseData.vo.GetFjxqByIdVo;
import com.example.common.mybatisPlus.page.PageParam;

/**
 * (HousingPrice)表服务接口
 *
 * @author 黄家力
 * @since 2026-11-15 23:55:21
 */
public interface HousingPriceService {

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/1/2 下午9:27
     * @param dto
     * @return IPage<GetFjxqByIdVo>
     */
    Page<GetFjxqByIdVo> getFjPageList(PageParam pageParam, GetFjPageListBo dto);
}
