package com.example.user.controller;

import com.example.user.pojo.dto.fastApi.addDto;
import com.example.user.pojo.vo.fastApi.EnvCheckVo;
import com.example.user.pojo.vo.fastApi.addVo;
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
    public addVo add(@RequestBody addDto request) {
        return pythonService.add(request.getA(), request.getB());
    }

    @GetMapping("/check")
    @Operation(summary = "检查FastAPI环境")
    public  EnvCheckVo envCheck() {
        return pythonService.check();
    }
}