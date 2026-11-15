package com.example.baseData.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.baseData.bo.GetFjPageListBo;
import com.example.baseData.entity.BaseRegionEntity;
import com.example.baseData.entity.HousingPriceEntity;
import com.example.baseData.mapper.BaseRegionMapper;
import com.example.baseData.mapper.HousingPriceMapper;
import com.example.baseData.service.HousingPriceService;
import com.example.baseData.vo.GetFjxqByIdVo;
import com.example.common.mybatisPlus.page.PageParam;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * (HousingPrice)表服务实现类
 *
 * @author 黄家力
 * @since 2026-11-15 23:55:21
 */
@Service
@Transactional
public class HousingPriceServiceImpl implements HousingPriceService {

    @Resource
    private BaseRegionMapper baseRegionMapper;

    @Resource
    private HousingPriceMapper housingPriceMapper;

    @Override
    @DS("postgres")
    public Page<GetFjxqByIdVo> getFjPageList(PageParam pageParam, GetFjPageListBo dto) {
        List<BaseRegionEntity> regions = baseRegionMapper.getRegionListByCondition(dto);

        if (regions == null || regions.isEmpty()) {
            return new Page<>();
        }

        Map<Long, BaseRegionEntity> regionMap = regions.stream()
                .collect(Collectors.toMap(BaseRegionEntity::getId, r -> r));
        List<Long> regionIds = new ArrayList<>(regionMap.keySet());

        Page<HousingPriceEntity> pricePage;
        if (pageParam == null) {
            List<HousingPriceEntity> allList = housingPriceMapper.selectPricePageByRegionIds(regionIds, dto);
            pricePage = new Page<>(1, allList.size());
            pricePage.setRecords(allList);
        } else {
            pricePage = housingPriceMapper.selectPricePageByRegionIds(pageParam.build(), regionIds, dto);
        }

        Page<GetFjxqByIdVo> result = new Page<>(pricePage.getCurrent(), pricePage.getSize(), pricePage.getTotal());
        result.setRecords(pricePage.getRecords().stream().map(hp -> {
            GetFjxqByIdVo vo = new GetFjxqByIdVo();
            BeanUtils.copyProperties(hp, vo);
            BaseRegionEntity r = regionMap.get(hp.getRegionId());
            if (r != null) {
                vo.setProvince(r.getProvince());
                vo.setCity(r.getCity());
                vo.setCounty(r.getCounty());
                vo.setTown(r.getTown());
            }
            return vo;
        }).collect(Collectors.toList()));
        return result;
    }
}
