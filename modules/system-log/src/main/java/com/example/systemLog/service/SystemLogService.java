package com.example.systemLog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.domain.R;
import com.example.systemLog.bo.systemLog.GetSystemLogPageBo;
import com.example.systemLog.bo.systemLog.SystemLogBo;
import com.example.systemLog.vo.systemLog.SystemLogVo;

public interface SystemLogService {

    /**
     * @description 查询系统日志分页列表
     * @author 黄家力
     * @date 2026/8/29 02:17
     * @param bo 系统日志查询对象
     * @return Page<SystemLogVo>
     */
    Page<SystemLogVo> getSystemLogPage(GetSystemLogPageBo bo);

    /**
     * @description 新增系统日志
     * @author 黄家力
     * @date 2026/8/29 02:18
     * @param bo 系统日志对象
     */
    void insertLog(SystemLogBo bo);

    /**
     * @description 查询系统日志详细
     * @author 黄家力
     * @date 2026/8/29 02:29
     * @param id 系统日志ID
     * @return 系统日志对象
     */
    R<SystemLogVo> selectLogById(Long id);
}
