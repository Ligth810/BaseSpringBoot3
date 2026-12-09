package com.example.systemApi.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemApi.bo.mail.MailLogQueryBo;
import com.example.systemApi.entity.SysMailLogEntity;
import com.example.systemApi.vo.mail.MailLogVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysMailLogMapper extends BaseMapperPlus<SysMailLogMapper, SysMailLogEntity> {

    /**
     * @description 分页查询邮件发送记录（动态条件见 SysMailLogMapper.xml）
     * @param page 分页参数
     * @param bo 查询参数
     * @return MailLogVo 分页
     */
    Page<MailLogVo> selectLogPage(Page<MailLogVo> page, @Param("bo") MailLogQueryBo bo);
}
