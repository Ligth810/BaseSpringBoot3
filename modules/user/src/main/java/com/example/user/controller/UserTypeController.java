package com.example.user.controller;

import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.common.satoken.utils.LoginHelper;
import com.example.user.mapper.UserTypeMapper;
import com.example.user.vo.userType.UserTypeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Validated
@RestController
@RequestMapping("/userType")
@Tag(name = "用户类型")
public class UserTypeController {

    @Autowired
    private UserTypeMapper userTypeMapper;

    @PostMapping("/getUserType")
    @Operation(summary = "查询系统用户类型")
    @Log(title = "用户类型", businessType = BusinessType.SELECT,logRate= LogRateEnum.INFO)
    public List<UserTypeVo> getUserType() {
        Long userTypeDm = LoginHelper.getLoginUser().getUserTypeDm();
        return userTypeMapper.getUserType(userTypeDm);
    }
}
