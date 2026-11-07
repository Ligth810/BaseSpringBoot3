package com.example.systemApi.message.mapper;

import com.example.systemApi.message.pojo.Do.SysMessage;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 消息记录Mapper接口
 */
@Mapper
public interface SysMessageMapper extends BaseMapperPlus<SysMessageMapper, SysMessage> {

    /**
     * @description 查询消息记录
     * @author 黄家力
     * @date 2026/11/5 23:55
     * @param category 消息分组
     * @return List<SysMessage>
     */
    List<SysMessage> selectMessageBox(@Param("category") String category,
                                       @Param("userId") String userId,
                                       @Param("days") int days,
                                       @Param("limit") int limit,
                                       @Param("globalUserIds") String globalUserIds);
}