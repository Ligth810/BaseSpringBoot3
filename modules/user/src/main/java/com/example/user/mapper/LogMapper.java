package com.example.user.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.user.pojo.Do.LogDo;
import com.example.user.pojo.dto.log.LogDto;
import com.example.user.pojo.vo.log.LogVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface LogMapper extends BaseMapperPlus<LogMapper, LogDo> {

    /**
     * @description 查询操作日志记录表分页
     * @author 黄家力
     * @date 2026/8/29 02:23
     * @param dto
     * @return Page<LogVo>
     */
    Page<LogVo> selectLogPage(Page<LogDo> page, LogDto dto);

    /**
     * @description 查询操作日志记录表列表
     * @author 黄家力
     * @date 2026/8/29 02:23
     * @param dto
     * @return List<LogVo>
     */
    List<LogVo> selectLogList(LogDto dto);
}
