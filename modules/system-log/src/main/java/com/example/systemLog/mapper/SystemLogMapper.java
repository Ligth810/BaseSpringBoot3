package com.example.systemLog.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemLog.entity.SystemLogEntity;
import com.example.systemLog.bo.systemLog.GetSystemLogPageBo;
import com.example.systemLog.vo.systemLog.SystemLogVo;
import org.apache.ibatis.annotations.Mapper;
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
    Page<SystemLogVo> selectLogPage(Page<SystemLogVo> page, GetSystemLogPageBo bo);

    /**
     * @description 查询操作日志记录表列表
     * @author 黄家力
     * @date 2026/8/29 02:23
     * @param bo
     * @return List<SystemLogVo>
     */
    List<SystemLogVo> selectLogList(GetSystemLogPageBo bo);
}
