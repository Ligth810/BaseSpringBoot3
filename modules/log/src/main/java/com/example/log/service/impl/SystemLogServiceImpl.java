package com.example.log.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.core.utils.MapstructUtils;
import com.example.common.core.utils.ip.AddressUtils;
import com.example.common.log.domain.LogEvent;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.log.mapper.SystemLogMapper;
import com.example.log.pojo.Do.SystemLogDo;
import com.example.log.pojo.dto.systemLog.SystemLogDto;
import com.example.log.pojo.vo.systemLog.SystemLogVo;
import com.example.log.service.SystemLogService;
import jakarta.annotation.Resource;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.Date;

@Service
public class SystemLogServiceImpl implements SystemLogService {

    @Resource
    private SystemLogMapper baseMapper;

    @Async
    @EventListener
    public void recordOper(LogEvent logEvent) {
        SystemLogDto systemLogDto = MapstructUtils.convert(logEvent, SystemLogDto.class);
        systemLogDto.setLocation(AddressUtils.getRealAddressByIP(systemLogDto.getIp()));
        insertLog(systemLogDto);
    }

    @Override
    public void insertLog(SystemLogDto dto) {
        SystemLogDo systemLogDo = MapstructUtils.convert(dto, SystemLogDo.class);
        systemLogDo.setTime(new Date());
        baseMapper.insert(systemLogDo);
    }

    @Override
    public Page<SystemLogVo> selectPageLogList(SystemLogDto dto, PageParam pageParam) {
        return baseMapper.selectLogPage(pageParam.build(), dto);
    }

    @Override
    public int deleteLogByIds(Long[] operIds) {
        return baseMapper.deleteBatchIds(Arrays.asList(operIds));
    }

    @Override
    public SystemLogVo selectLogById(Long id) {
        SystemLogDo systemLogDo = baseMapper.selectById(id);
        SystemLogVo systemLogVo = new SystemLogVo();
        BeanCopyUtils.copy(systemLogDo, systemLogVo);
        return systemLogVo;
    }

    @Override
    public void cleanLog() {
        baseMapper.delete(new LambdaQueryWrapper<>());
    }
}
