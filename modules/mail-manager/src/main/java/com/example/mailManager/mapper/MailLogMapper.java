package com.example.mailManager.mapper;

import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.mailManager.entity.MailLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MailLogMapper extends BaseMapperPlus<MailLogMapper, MailLogEntity> {
}
