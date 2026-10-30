package com.example.common.core.utils.snowflake.utils;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

/**
 * ID生成工具类
 * 提供静态方法方便调用
 */
public class IdUtils {

    private static Snowflake snowflake = IdUtil.getSnowflake();

    /**
     * 自定义参数生成雪花算法ID
     *
     * @return 唯一ID
     */
    public static Long snowflakeUseID(long workerId, long dataCenterId){
        Snowflake snowflake = IdUtil.getSnowflake(workerId, dataCenterId);
        return snowflake.nextId();
    }

    /**
     * 生成雪花算法ID
     *
     * @return 唯一ID
     */
    public static Long snowflake(){
        Snowflake snowflake = IdUtil.getSnowflake(1, 1);
        return snowflake.nextId();
    }

    /**
     * 解析ID获取生成时间
     *
     * @param id 雪花ID
     * @return 生成时间戳
     */
    public static long getSnowflakeNextId(long id) {
        return IdUtil.getSnowflakeNextId();
    }

    /**
     * 生成雪花算法ID字符串
     *
     * @return 唯一ID字符串
     */
    public static String getSnowflakeNextIdStr() {
        return IdUtil.getSnowflakeNextIdStr();
    }


    /**
     * 生成long 类型的ID
     * @return
     */
    public static Long getId() {
        return snowflake.nextId();
    }

    /**
     * 生成String 类型的ID
     * @return
     */
    public static String getIdStr() {
        return snowflake.nextIdStr();
    }

    /**
     * 生成机器ID
     * @return
     */
    public static Long getWorkerId() {
        return IdUtil.getWorkerId(1,1);
    }

    /**
     * 生成数据ID
     * @return
     */
    public static Long getDataCenterId() {
        return IdUtil.getDataCenterId(1);
    }
}