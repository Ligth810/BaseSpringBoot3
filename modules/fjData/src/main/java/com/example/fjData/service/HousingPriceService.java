package com.example.fjData.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.fjData.bo.GetFjPageListBo;
import com.example.fjData.vo.GetFjxqByIdVo;

public interface HousingPriceService {

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/1/2 下午9:27
     * @param bo 查询参数
     * @return IPage<GetFjxqByIdVo>
     */
    Page<GetFjxqByIdVo> getFjPageList(PageParam pageParam, GetFjPageListBo bo);
}
