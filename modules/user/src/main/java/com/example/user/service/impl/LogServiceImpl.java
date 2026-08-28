package com.example.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.core.utils.MapstructUtils;
import com.example.common.core.utils.ip.AddressUtils;
import com.example.common.log.domain.LogEvent;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.user.mapper.LogMapper;
import com.example.user.pojo.Do.LogDo;
import com.example.user.pojo.dto.log.LogDto;
import com.example.user.pojo.vo.log.LogVo;
import com.example.user.service.LogService;
import jakarta.annotation.Resource;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;

@Service
public class LogServiceImpl implements LogService {

    @Resource
    private LogMapper baseMapper;

    @Async
    @EventListener
    public void recordOper(LogEvent logEvent) {
        LogDto logDto = MapstructUtils.convert(logEvent, LogDto.class);
        logDto.setLocation(AddressUtils.getRealAddressByIP(logDto.getIp()));
        insertLog(logDto);
    }

    @Override
    public void insertLog(LogDto dto) {
        LogDo logDo = MapstructUtils.convert(dto, LogDo.class);
        logDo.setTime(new Date());
        baseMapper.insert(logDo);
    }

    @Override
    public Page<LogVo> selectPageLogList(LogDto dto, PageParam pageParam) {
        return baseMapper.selectLogPage(pageParam.build(), dto);
    }

    @Override
    public int deleteLogByIds(Long[] operIds) {
        return baseMapper.deleteBatchIds(Arrays.asList(operIds));
    }

    @Override
    public LogVo selectLogById(Long id) {
        LogDo logDo = baseMapper.selectById(id);
        LogVo logVo = new LogVo();
        BeanCopyUtils.copy(logDo, logVo);
        return logVo;
    }

    @Override
    public void cleanLog() {
        baseMapper.delete(new LambdaQueryWrapper<>());
    }
}
