package com.example.systemApi.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemApi.bo.mail.MailTemplateQueryBo;
import com.example.systemApi.entity.SysMailTemplateEntity;
import com.example.systemApi.vo.mail.MailTemplateVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysMailTemplateMapper extends BaseMapperPlus<SysMailTemplateMapper, SysMailTemplateEntity> {

    /**
     * @description 分页查询邮件模板（动态条件见 MailTemplateMapper.xml）
     * @param page 分页参数
     * @param bo 查询参数
     * @return MailTemplateVo 分页
     */
    Page<MailTemplateVo> selectTemplatePage(Page<MailTemplateVo> page, @Param("bo") MailTemplateQueryBo bo);

    /**
     * @description 根据模板编码查询启用状态的模板
     * @param templateCode 模板编码
     * @return MailTemplateEntity
     */
    SysMailTemplateEntity selectEnabledByCode(@Param("templateCode") String templateCode);

    /**
     * @description 统计模板编码相同的模板数量（excludeId 非空时排除该模板自身）
     * @param templateCode 模板编码
     * @param excludeId 需要排除的模板ID
     * @return 数量
     */
    int countByCode(@Param("templateCode") String templateCode, @Param("excludeId") Long excludeId);
}
