package com.example.systemLog.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.api.domain.entity.EventLogEntity;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemLog.bo.eventLog.GetEventLogPageListBo;
import com.example.systemLog.vo.eventLog.GetEventLogPageListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface EventLogMapper extends BaseMapperPlus<EventLogMapper, EventLogEntity> {
    
    /**  
     * @description 获取日志列表
     * @author 黄家力
     * @date 2026/1/2 下午10:37
     * @param bo
     * @return Page<GetEventLogPageListVo>
     */
    Page<GetEventLogPageListVo> getEventLogPage(Page<GetEventLogPageListVo> page, @Param("bo") GetEventLogPageListBo bo, @Param("username") String username, @Param("userTypeDm") Long userTypeDm);

    /**
     * @description 获取日志列表
     * @author 黄家力
     * @date 2026/1/2 下午10:37
     * @param bo
     * @return List<GetEventLogPageListVo>
     */
    List<GetEventLogPageListVo> getEventLogPage(@Param("bo") GetEventLogPageListBo bo, @Param("username") String username, @Param("userTypeDm") Long userTypeDm);
}