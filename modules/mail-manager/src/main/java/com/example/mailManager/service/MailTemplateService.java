package com.example.mailManager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mailManager.bo.MailTemplateBo;
import com.example.mailManager.bo.MailTemplateQueryBo;
import com.example.mailManager.vo.MailTemplateVo;
import java.util.List;
import java.util.Map;

/**
 * 邮件模板管理服务
 */
public interface MailTemplateService {

    /**
     * 分页查询邮件模板
     */
    Page<MailTemplateVo> pageList(MailTemplateQueryBo bo);

    /**
     * 根据ID查询邮件模板
     */
    MailTemplateVo getById(Long id);

    /**
     * 新增邮件模板（模板编码唯一）
     */
    boolean add(MailTemplateBo bo);

    /**
     * 修改邮件模板
     */
    boolean update(MailTemplateBo bo);

    /**
     * 批量删除邮件模板
     */
    boolean deleteByIds(List<Long> ids);

    /**
     * 根据模板编码渲染邮件主题和正文（占位符 ${key} 替换，渲染后仍有未替换占位符则报错）
     *
     * @param templateCode 模板编码
     * @param params       占位符参数
     * @return [0]=主题, [1]=正文
     */
    String[] renderByCode(String templateCode, Map<String, String> params);
}
