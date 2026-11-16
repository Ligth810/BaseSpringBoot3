package com.example.baseData.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.datasource.Sharding;
import com.example.baseData.bo.GetFjPageListBo;
import org.apache.ibatis.annotations.Mapper;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.baseData.entity.BaseRegionEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
@Sharding("postgres")
public interface BaseRegionMapper extends BaseMapperPlus<BaseRegionMapper, BaseRegionEntity> {

    /**
     * @description 查询区域列表
     * @author 黄家力
     * @date 2026/10/21 13:53
     * @param bo
     * @return List<BaseRegionEntity>
     */
    List<BaseRegionEntity> getRegionListByCondition(@Param("bo") GetFjPageListBo bo);
}