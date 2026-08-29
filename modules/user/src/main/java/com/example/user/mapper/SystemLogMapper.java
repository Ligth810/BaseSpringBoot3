package com.example.user.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.user.pojo.Do.SystemLogDo;
import com.example.user.pojo.dto.log.SystemLogDto;
import com.example.user.pojo.vo.log.SystemLogVo;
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
    Page<SystemLogVo> selectLogPage(Page<SystemLogDo> page, SystemLogDto dto);

    /**
     * @description 查询操作日志记录表列表
     * @author 黄家力
     * @date 2026/8/29 02:23
     * @param dto
     * @return List<LogVo>
     */
    List<SystemLogVo> selectLogList(SystemLogDto dto);
}
