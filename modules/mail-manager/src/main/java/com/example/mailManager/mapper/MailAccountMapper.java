package com.example.mailManager.mapper;

import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.mailManager.entity.MailAccountEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MailAccountMapper extends BaseMapperPlus<MailAccountMapper, MailAccountEntity> {
}
