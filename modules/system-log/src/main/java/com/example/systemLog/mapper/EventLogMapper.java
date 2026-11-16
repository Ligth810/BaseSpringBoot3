package com.example.systemLog.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.domain.entity.EventLogEntity;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.systemLog.pojo.dto.eventLog.GetEventLogPageListDto;
import com.example.systemLog.pojo.vo.eventLog.GetEventLogPageListVo;
import com.example.systemLog.pojo.vo.eventLog.MostPopularAreaVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface EventLogMapper extends BaseMapperPlus<EventLogMapper, EventLogEntity> {
    
    /**  
     * @description 获取日志列表
     * @author 黄家力
     * @date 2026/1/2 下午10:37
     * @param dto
     * @return IPage<GetLogPageListVo>
     */
    IPage<GetEventLogPageListVo> getEventLogPageList(IPage<GetEventLogPageListVo> page, @Param("dto") GetEventLogPageListDto dto, @Param("username") String username, @Param("userTypeDm") Long userTypeDm);
    
    /**  
     * @description 获取最受欢迎的地区
     * @author 黄家力
     * @date 2026/3/5 上午9:40
     * @return List<MostPopularAreaVO>
     */
    List<MostPopularAreaVO> getMostPopularArea();

    /**
     * @description 获取预测次数
     * @author 黄家力
     * @date 2026/3/5 上午9:48
     * @return Integer
     */
    @Select("SELECT COUNT(*) FROM event_log WHERE type = 'predict'")
    Integer getPredictCount();
}