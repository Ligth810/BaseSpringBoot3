package com.example.systemApi.mapper;

import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemApi.entity.MailLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MailLogMapper extends BaseMapperPlus<MailLogMapper, MailLogEntity> {
}
