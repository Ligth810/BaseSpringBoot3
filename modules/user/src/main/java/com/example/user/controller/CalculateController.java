package com.example.user.controller;

import com.example.common.log.annotation.Log;
import com.example.common.log.enums.BusinessType;
import com.example.common.log.enums.LogRateEnum;
import com.example.user.bo.fastApi.addBo;
import com.example.user.vo.fastApi.EnvCheckVo;
import com.example.user.vo.fastApi.addVo;
import com.example.user.service.PythonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fastapi")
@Tag(name = "FastAPI接口", description = "FastAPI接口")
public class CalculateController {

    @Autowired
    private PythonService pythonService;

    @PostMapping("/add")
    @Operation(summary = "计算两个数之和")
    @Log(title = "FastAPI接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public addVo add(@RequestBody addBo request) {
        return pythonService.add(request.getA(), request.getB());
    }

    @GetMapping("/check")
    @Operation(summary = "检查FastAPI环境")
    @Log(title = "FastAPI接口", businessType= BusinessType.OTHER,logRate= LogRateEnum.INFO)
    public  EnvCheckVo envCheck() {
        return pythonService.check();
    }
}