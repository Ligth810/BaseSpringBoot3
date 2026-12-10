package com.example.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.user.entity.UserTypeEntity;
import com.example.user.vo.userType.UserTypeVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface UserTypeMapper extends BaseMapper<UserTypeEntity> {

    /**
     * 查询系统用户类型
     * @return 用户类型
     */
    @Select("select * from user_type where type_dm <= #{userTypeDm}")
    List<UserTypeVo> getUserType(Long userTypeDm);
}
