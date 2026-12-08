package com.example.mailManager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.exception.ServiceException;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.core.utils.StringUtils;
import com.example.common.mybatisPlus.page.PageParam;
import com.example.mailManager.bo.MailTemplateBo;
import com.example.mailManager.bo.MailTemplateQueryBo;
import com.example.mailManager.entity.MailTemplateEntity;
import com.example.mailManager.mapper.MailTemplateMapper;
import com.example.mailManager.service.MailTemplateService;
import com.example.mailManager.vo.MailTemplateVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MailTemplateServiceImpl implements MailTemplateService {

    /**
     * 占位符格式：${key}
     */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\$\\{(.+?)}");

    @Autowired
    private MailTemplateMapper mailTemplateMapper;

    @Override
    public Page<MailTemplateVo> pageList(MailTemplateQueryBo bo) {
        LambdaQueryWrapper<MailTemplateEntity> lqw = new LambdaQueryWrapper<>();
        lqw.like(StringUtils.isNotBlank(bo.getTemplateName()), MailTemplateEntity::getTemplateName, bo.getTemplateName());
        lqw.eq(StringUtils.isNotBlank(bo.getTemplateCode()), MailTemplateEntity::getTemplateCode, bo.getTemplateCode());
        lqw.eq(StringUtils.isNotBlank(bo.getBusinessType()), MailTemplateEntity::getBusinessType, bo.getBusinessType());
        lqw.eq(bo.getStatus() != null, MailTemplateEntity::getStatus, bo.getStatus());
        lqw.orderByDesc(MailTemplateEntity::getCreateTime);
        return mailTemplateMapper.selectVoPage(BeanCopyUtils.copy(bo, new PageParam()).build(), lqw, MailTemplateVo.class);
    }

    @Override
    public MailTemplateVo getById(Long id) {
        return mailTemplateMapper.selectVoById(id, MailTemplateVo.class);
    }

    @Override
    public boolean add(MailTemplateBo bo) {
        checkCodeUnique(bo.getTemplateCode(), null);
        MailTemplateEntity entity = BeanCopyUtils.copy(bo, MailTemplateEntity.class);
        entity.setId(null);
        entity.setCreateTime(new Date());
        return mailTemplateMapper.insert(entity) > 0;
    }

    @Override
    public boolean update(MailTemplateBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("模板ID不能为空");
        }
        if (mailTemplateMapper.selectById(bo.getId()) == null) {
            throw new ServiceException("邮件模板不存在");
        }
        checkCodeUnique(bo.getTemplateCode(), bo.getId());
        MailTemplateEntity entity = BeanCopyUtils.copy(bo, MailTemplateEntity.class);
        entity.setUpdateTime(new Date());
        return mailTemplateMapper.updateById(entity) > 0;
    }

    @Override
    public boolean deleteByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的模板");
        }
        return mailTemplateMapper.deleteByIds(ids) > 0;
    }

    @Override
    public String[] renderByCode(String templateCode, Map<String, String> params) {
        MailTemplateEntity entity = mailTemplateMapper.selectOne(new LambdaQueryWrapper<MailTemplateEntity>()
                .eq(MailTemplateEntity::getTemplateCode, templateCode)
                .eq(MailTemplateEntity::getStatus, 0)
                .last("limit 1"));
        if (entity == null) {
            throw new ServiceException("邮件模板不存在或已停用: " + templateCode);
        }
        String subject = render(entity.getSubject(), params);
        String content = render(entity.getContent(), params);
        // 渲染后仍存在占位符说明参数缺失
        String missing = findPlaceholders(subject + content);
        if (StringUtils.isNotBlank(missing)) {
            throw new ServiceException("模板参数缺失: " + missing);
        }
        return new String[]{subject, content};
    }

    /**
     * 替换 ${key} 占位符
     */
    private String render(String text, Map<String, String> params) {
        if (StringUtils.isBlank(text) || params == null || params.isEmpty()) {
            return text;
        }
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                text = text.replace("${" + entry.getKey() + "}", entry.getValue());
            }
        }
        return text;
    }

    /**
     * 查找文本中剩余的占位符参数名，逗号分隔返回
     */
    private String findPlaceholders(String text) {
        if (StringUtils.isBlank(text)) {
            return "";
        }
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(text);
        StringBuilder names = new StringBuilder();
        while (matcher.find()) {
            if (!names.isEmpty()) {
                names.append(",");
            }
            names.append(matcher.group(1).trim());
        }
        return names.toString();
    }

    /**
     * 校验模板编码唯一（excludeId 非空时排除该模板自身）
     */
    private void checkCodeUnique(String templateCode, Long excludeId) {
        LambdaQueryWrapper<MailTemplateEntity> lqw = new LambdaQueryWrapper<>();
        lqw.eq(MailTemplateEntity::getTemplateCode, templateCode);
        lqw.ne(excludeId != null, MailTemplateEntity::getId, excludeId);
        if (mailTemplateMapper.selectCount(lqw) > 0) {
            throw new ServiceException("模板编码已存在: " + templateCode);
        }
    }
}
