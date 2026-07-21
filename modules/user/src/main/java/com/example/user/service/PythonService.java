package com.example.user.service;

import com.example.user.pojo.vo.fastApi.EnvCheckVo;
import com.example.user.pojo.vo.fastApi.addVo;

public interface PythonService {

    /**
     * 加法计算
     */
    addVo add(double a, double b);

    /**
     * 健康检查
     */
    EnvCheckVo check();
}