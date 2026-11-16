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
import com.example.systemLog.entity.SystemLogEntity;
import com.example.systemLog.bo.systemLog.GetSystemLogPageBo;
import com.example.systemLog.bo.systemLog.SystemLogBo;
import com.example.systemLog.vo.systemLog.SystemLogVo;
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
        SystemLogBo systemLogBo = MapstructUtils.convert(systemLog, SystemLogBo.class);
        systemLogBo.setLocation(AddressUtils.getRealAddressByIP(systemLogBo.getIp()));
        insertLog(systemLogBo);
    }

    @Override
    public void insertLog(SystemLogBo dto) {
        SystemLogEntity systemLogEntity = MapstructUtils.convert(dto, SystemLogEntity.class);
        systemLogEntity.setTime(new Date());
        baseMapper.insert(systemLogEntity);
    }

    @Override
    public Page<SystemLogVo> selectPageLogList(GetSystemLogPageBo dto, PageParam pageParam) {
        return baseMapper.selectLogPage(pageParam.build(), dto);
    }

    @Override
    public int deleteLogByIds(Long[] operIds) {
        return baseMapper.deleteBatchIds(Arrays.asList(operIds));
    }

    @Override
    public R<SystemLogVo> selectLogById(Long id) {
        SystemLogEntity systemLogEntity = baseMapper.selectById(id);
        if (systemLogEntity == null) {
            return R.fail("操作日志不存在");
        }
        SystemLogVo systemLogVo = new SystemLogVo();
        BeanCopyUtils.copy(systemLogEntity, systemLogVo);
        return R.ok(systemLogVo);
    }

    @Override
    public void cleanLog() {
        baseMapper.delete(new LambdaQueryWrapper<>());
    }
}
