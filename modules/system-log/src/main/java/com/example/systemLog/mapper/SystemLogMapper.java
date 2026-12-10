package com.example.systemLog.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemLog.entity.SystemLogEntity;
import com.example.systemLog.bo.systemLog.GetSystemLogPageBo;
import com.example.systemLog.vo.systemLog.SystemLogVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface SystemLogMapper extends BaseMapperPlus<SystemLogMapper, SystemLogEntity> {

    /**
     * @description 查询操作日志记录表分页
     * @author 黄家力
     * @date 2026/8/29 02:23
     * @param bo
     * @return Page<LogVo>
     */
    Page<SystemLogVo> getSystemLogPage(Page<SystemLogVo> page, @Param("bo") GetSystemLogPageBo bo, @Param("username") String username, @Param("userTypeDm") Long userTypeDm);

    /**
     * @description 查询操作日志记录表列表
     * @author 黄家力
     * @date 2026/8/29 02:23
     * @param bo
     * @return List<SystemLogVo>
     */
    List<SystemLogVo> getSystemLogPage(@Param("bo") GetSystemLogPageBo bo, @Param("username") String username, @Param("userTypeDm") Long userTypeDm);

    /**
     * @description 获取所有模块名
     * @author 黄家力
     * @date 2026/12/11 02:23
     */
    @Select("select distinct title from system_log")
    List<String> getAllTitle();

    /**
     * @description 获取所有请求方式
     * @author 黄家力
     * @date 2026/12/11 02:23
     */
    @Select("select distinct request_method from system_log")
    List<String> getAllRequestMethods();
}
