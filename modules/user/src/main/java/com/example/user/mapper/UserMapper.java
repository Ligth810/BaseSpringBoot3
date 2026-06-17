package com.example.user.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import com.example.user.pojo.Do.UserDo;
import com.example.user.pojo.dto.user.SelectUserListDto;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapperPlus<UserMapper, UserDo> {

    /**
    *@Description 查询用户列表
    *@param
    *@author 黄家力
    *@date 2026/3/10 10:41
    *@return
    */
    Page<UserDo> selectUserList(Page<UserDo> page, SelectUserListDto dto);
}