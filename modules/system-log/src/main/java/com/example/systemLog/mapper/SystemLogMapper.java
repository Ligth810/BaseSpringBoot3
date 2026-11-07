package com.example.systemLog.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemLog.pojo.Do.SystemLogDo;
import com.example.systemLog.pojo.dto.systemLog.GetSystemLogPageDto;
import com.example.systemLog.pojo.vo.systemLog.SystemLogVo;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface SystemLogMapper extends BaseMapperPlus<SystemLogMapper, SystemLogDo> {

    /**
     * @description 查询操作日志记录表分页
     * @author 黄家力
     * @date 2026/8/29 02:23
     * @param dto
     * @return Page<LogVo>
     */
    Page<SystemLogVo> selectLogPage(Page<SystemLogVo> page, GetSystemLogPageDto dto);

    /**
     * @description 查询操作日志记录表列表
     * @author 黄家力
     * @date 2026/8/29 02:23
     * @param dto
     * @return List<SystemLogVo>
     */
    List<SystemLogVo> selectLogList(GetSystemLogPageDto dto);
}
