package com.example.mailManager.mapper;

import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.mailManager.entity.MailTemplateEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MailTemplateMapper extends BaseMapperPlus<MailTemplateMapper, MailTemplateEntity> {
}
