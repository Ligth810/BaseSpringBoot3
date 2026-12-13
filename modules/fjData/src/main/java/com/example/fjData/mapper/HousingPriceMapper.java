package com.example.fjData.mapper;

import com.baomidou.mybatisplus.extension.plugins.datasource.Sharding;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fjData.bo.GetFjPageListBo;
import com.example.fjData.entity.HousingPriceEntity;
import org.apache.ibatis.annotations.Mapper;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import java.util.List;

@Mapper
@Sharding("postgres")
public interface HousingPriceMapper extends BaseMapperPlus<HousingPriceMapper, HousingPriceEntity> {


    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/10/20 下午8:51
     * @param bo
     * @return Page<HousingPriceEntity>
     */
    Page<HousingPriceEntity> selectPricePageByRegionIds(Page<HousingPriceEntity> page, List<Long> regionIds, GetFjPageListBo bo);

    /**
     * @description 获取房价数据
     * @author 黄家力
     * @date 2026/10/20 下午8:51
     * @param bo
     * @return List<HousingPriceEntity>
     */
    List<HousingPriceEntity> selectPricePageByRegionIds(List<Long> regionIds, GetFjPageListBo bo);
}