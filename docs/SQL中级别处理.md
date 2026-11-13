<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.detech.dems.gxskym.ymaz.mapper.DSlgcwcymaztzMapper">
    
    <select id="getAllGcmcwcList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.ymazgl.GcmcwcVo">
        select row_number() over(order by gcmc) rowpx, a.*
        from (
        with t as (
        select ssslgcjbxx_id,province_code,city_code,county_code,max(ljwc) ljwc,
        (select bjdwc
        from d_slgcwcymaztz tz2
        where nvl(tz2.sc, 0) = 0
        and tz2.ssslgcjbxx_id = tz.ssslgcjbxx_id
        and nvl(tz2.province_code, '') = nvl(tz.province_code, '')
        and nvl(tz2.city_code, '') = nvl(tz.city_code, '')
        and nvl(tz2.county_code, '') = nvl(tz.county_code, '')
        and tz2.nd = #{bo.nd}
        and tz2.jddm = #{bo.jddm}
        ) bjdwc
        from d_slgcwcymaztz tz
        where nvl(tz.sc, 0) = 0
        <if test="code != null and code != ''">
            <choose>
                <when test="jb == '2'.toString()">
                    and tz.province_code = #{code}
                </when>
                <when test="jb == '3'.toString()">
                    and tz.city_code = #{code}
                </when>
                <when test="jb == '4'.toString()">
                    and tz.county_code = #{code}
                </when>
                <when test="jb == '5'.toString()">
                    and tz.town_code = #{code}
                </when>
                <when test="jb == '6'.toString()">
                    and tz.vallige_code = #{code}
                </when>
                <when test="jb == '7'.toString()">
                    and tz.villager_group_code = #{code}
                </when>
            </choose>
        </if>
        <if test="bo.gcmc != null and bo.gcmc != ''">
            AND exists (
            select 1
            from d_slgcjbqk_gx gx
            where gx.id = tz.ssslgcjbxx_id
            and gx.gcmc LIKE CONCAT('%', #{bo.gcmc}, '%')
            )
        </if>
        group by ssslgcjbxx_id,province_code,city_code,county_code
        )
        select distinct ssslgcjbxx_id as ssslgcjbxxId,
        (select gcmc
        from d_slgcjbqk_gx gx
        where gx.id = tt.ssslgcjbxx_id) as gcmc,
        (select sum(ljwc)
        from t t2
        where t2.ssslgcjbxx_id = tt.ssslgcjbxx_id) as ljwc,
        (select sum(bjdwc)
        from t t2
        where t2.ssslgcjbxx_id = tt.ssslgcjbxx_id) as bjdwc
        from t tt
        ) a
    </select>
    
    <select id="getYmazwctzHszPageList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.ymazgl.HszPageListVo">
        select * from (
        select row_number() over(order by gcmc) rowpx, a.*
        from (
        select gc.id gcid,
        gc.gcmc,
        tz.*,
        concat(concat('附件（',get_attach_num_bykeystr('d_slgcwcymaztz','fj',fjid)),'）') fj
        from d_slgcwcymaztz tz
        left join (select id, gcmc from d_slgcjbqk_gx) gc
        on tz.ssslgcjbxx_id = gc.id
        where nvl(tz.sc, 0) = 1
        <if test="code != null and code != ''">
            <choose>
                <when test="jb == '2'.toString()">
                    and tz.province_code = #{code}
                </when>
                <when test="jb == '3'.toString()">
                    and tz.city_code = #{code}
                </when>
                <when test="jb == '4'.toString()">
                    and tz.county_code = #{code}
                </when>
                <when test="jb == '5'.toString()">
                    and tz.town_code = #{code}
                </when>
                <when test="jb == '6'.toString()">
                    and tz.vallige_code = #{code}
                </when>
                <when test="jb == '7'.toString()">
                    and tz.villager_group_code = #{code}
                </when>
            </choose>
        </if>
        <if test="bo.nd != null and bo.nd != ''">
            and tz.nd = #{bo.nd}
        </if>
        <if test="bo.jddm != null and bo.jddm != ''">
            and tz.jddm = #{bo.jddm}
        </if>
        <if test="bo.gcmc != null and bo.gcmc != ''">
            and gc.gcmc like concat('%', #{bo.gcmc}, '%')
        </if>
        ) a
        ) t
    </select>
    
    <select id="getYmazwctztzList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.tjtz.YmazwctztzListVo">
        select *
        from (
        select a.*
        from (
        select gc.id gcid,gc.gcmc,tz.*,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 1) zj1,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 2) zj2,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 3) zj3,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 4) zj4,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 5) zj5,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 6) zj6,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 7) zj7,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 8) zj8,
        (select tzje from d_slgcwcymazfxtz where ssslgcwcymaztz_id = tz.id and zjlxdm = 9) zj9,
        concat(concat('附件（', get_attach_num_bykeystr('d_slgcwcymaztz', 'fj', fjid)), '）') fj
        from d_slgcwcymaztz tz
        left join (select id, gcmc from d_slgcjbqk_gx) gc
        on tz.ssslgcjbxx_id = gc.id
        where nvl(tz.sc, 0) = 0
        <if test="code != null and code != ''">
            <choose>
                <when test="jb == '2'.toString()">
                    and tz.province_code = #{code}
                </when>
                <when test="jb == '3'.toString()">
                    and tz.city_code = #{code}
                </when>
                <when test="jb == '4'.toString()">
                    and tz.county_code = #{code}
                </when>
                <when test="jb == '5'.toString()">
                    and tz.town_code = #{code}
                </when>
                <when test="jb == '6'.toString()">
                    and tz.vallige_code = #{code}
                </when>
                <when test="jb == '7'.toString()">
                    and tz.villager_group_code = #{code}
                </when>
            </choose>
        </if>
        ) a
        where 1 = 1
        <if test="bo.nd != null and bo.nd != ''">
            and a.nd = #{bo.nd}
        </if>
        <if test="bo.jddm != null and bo.jddm != ''">
            and a.jddm = #{bo.jddm}
        </if>
        <if test="bo.gcmc != null and bo.gcmc != ''">
            and a.gcmc like concat('%', #{bo.gcmc}, '%')
        </if>
        ) t
    </select>
    
    <select id="getYmazwctzHszCount" resultType="java.lang.Integer">
        select count(*)
        from d_slgcwcymaztz tz
        left join (select id, gcmc from d_slgcjbqk_gx) gc
        on tz.ssslgcjbxx_id = gc.id
        where nvl(tz.sc, 0) = 1
        <if test="code != null and code != ''">
            <choose>
                <when test="jb == '2'.toString()">
                    and tz.province_code = #{code}
                </when>
                <when test="jb == '3'.toString()">
                    and tz.city_code = #{code}
                </when>
                <when test="jb == '4'.toString()">
                    and tz.county_code = #{code}
                </when>
                <when test="jb == '5'.toString()">
                    and tz.town_code = #{code}
                </when>
                <when test="jb == '6'.toString()">
                    and tz.vallige_code = #{code}
                </when>
                <when test="jb == '7'.toString()">
                    and tz.villager_group_code = #{code}
                </when>
            </choose>
        </if>
    </select>
</mapper>