package com.example.mailManager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.core.utils.StringUtils;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.mailManager.bo.MailLogQueryBo;
import com.example.mailManager.entity.MailLogEntity;
import com.example.mailManager.mapper.MailLogMapper;
import com.example.mailManager.service.MailLogService;
import com.example.mailManager.vo.MailLogVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MailLogServiceImpl implements MailLogService {

    @Autowired
    private MailLogMapper mailLogMapper;

    @Override
    public Page<MailLogVo> pageList(MailLogQueryBo bo) {
        LambdaQueryWrapper<MailLogEntity> lqw = new LambdaQueryWrapper<>();
        lqw.like(StringUtils.isNotBlank(bo.getToAddress()), MailLogEntity::getToAddress, bo.getToAddress());
        lqw.eq(StringUtils.isNotBlank(bo.getBusinessType()), MailLogEntity::getBusinessType, bo.getBusinessType());
        lqw.eq(StringUtils.isNotBlank(bo.getTemplateCode()), MailLogEntity::getTemplateCode, bo.getTemplateCode());
        lqw.eq(bo.getAccountId() != null, MailLogEntity::getAccountId, bo.getAccountId());
        lqw.eq(bo.getStatus() != null, MailLogEntity::getStatus, bo.getStatus());
        lqw.orderByDesc(MailLogEntity::getSendTime);
        return mailLogMapper.selectVoPage(BeanCopyUtils.copy(bo, new PageParam()).build(), lqw, MailLogVo.class);
    }
}
