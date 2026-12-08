package com.example.user.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.user.bo.user.GetUserListBo;
import com.example.user.entity.UserEntity;
import com.example.user.bo.user.SelectUserListBo;
import com.example.user.vo.user.GetUserListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface UserMapper extends BaseMapperPlus<UserMapper, UserEntity> {

    /**
     * @description 获取用户列表
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param page 分页参数
     * @param bo 查询参数
     * @return GetUserListVo
     */
    Page<GetUserListVo> getUserList(Page<GetUserListVo> page, GetUserListBo bo);

    /**
     * @description 获取用户列表
     * @author 黄家力
     * @date 2026/1/2 下午8:51
     * @param bo 查询参数
     * @return GetUserListVo
     */
    List<GetUserListVo> getUserList(@Param("bo") GetUserListBo bo);

    /**
     * @description 获取用户回收站列表
     * @author 黄家力
     * @date 2026/3/30 下午1:45
     * @param bo 分页参数
     * @return GetUserListVo
     */
    Page<GetUserListVo> getUserRecycleList(Page<GetUserListVo> page, GetUserListBo bo);

    /**
     * @description 查询用户id列表
     * @author 黄家力
     * @date 2026/8/7 22:47
     */
    @Select("select id from user")
    List<Long> selectUserIdList();
}