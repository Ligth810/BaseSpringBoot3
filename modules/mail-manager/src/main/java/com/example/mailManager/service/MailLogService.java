package com.example.mailManager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mailManager.bo.MailLogQueryBo;
import com.example.mailManager.vo.MailLogVo;

/**
 * 邮件发送记录查询服务
 */
public interface MailLogService {

    /**
     * 分页查询发送记录
     */
    Page<MailLogVo> pageList(MailLogQueryBo bo);
}
