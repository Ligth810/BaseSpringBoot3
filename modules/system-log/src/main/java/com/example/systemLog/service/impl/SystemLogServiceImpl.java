package com.example.systemLog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.core.utils.MapstructUtils;
import com.example.common.core.utils.ip.AddressUtils;
import com.example.common.log.domain.SystemLog;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.systemLog.mapper.SystemLogMapper;
import com.example.systemLog.pojo.Do.SystemLogDo;
import com.example.systemLog.pojo.dto.systemLog.GetSystemLogPageDto;
import com.example.systemLog.pojo.dto.systemLog.SystemLogDto;
import com.example.systemLog.pojo.vo.systemLog.SystemLogVo;
import com.example.systemLog.service.SystemLogService;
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
    public void recordOper(SystemLog systemLog) {
        SystemLogDto systemLogDto = MapstructUtils.convert(systemLog, SystemLogDto.class);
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
    public Page<SystemLogVo> selectPageLogList(GetSystemLogPageDto dto, PageParam pageParam) {
        return baseMapper.selectLogPage(pageParam.build(), dto);
    }

    @Override
    public int deleteLogByIds(Long[] operIds) {
        return baseMapper.deleteBatchIds(Arrays.asList(operIds));
    }

    @Override
    public R<SystemLogVo> selectLogById(Long id) {
        SystemLogDo systemLogDo = baseMapper.selectById(id);
        if (systemLogDo == null) {
            return R.fail("操作日志不存在");
        }
        SystemLogVo systemLogVo = new SystemLogVo();
        BeanCopyUtils.copy(systemLogDo, systemLogVo);
        return R.ok(systemLogVo);
    }

    @Override
    public void cleanLog() {
        baseMapper.delete(new LambdaQueryWrapper<>());
    }
}
