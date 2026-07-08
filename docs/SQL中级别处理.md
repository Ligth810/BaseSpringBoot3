<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.detech.dems.gxskym.ymaz.mapper.DSlgcwcymaztzMapper">

    <resultMap type="com.detech.dems.gxskym.ymaz.entity.DSlgcwcymaztzEntity" id="DSlgcwcymaztzMap">
        <result property="id" column="id" jdbcType="VARCHAR"/>
        <result property="ssslgcjbxxId" column="ssslgcjbxx_id" jdbcType="VARCHAR"/>
        <result property="nd" column="nd" jdbcType="INTEGER"/>
        <result property="jddm" column="jddm" jdbcType="INTEGER"/>
        <result property="jdmc" column="jdmc" jdbcType="VARCHAR"/>
        <result property="provinceCode" column="province_code" jdbcType="VARCHAR"/>
        <result property="provinceName" column="province_name" jdbcType="VARCHAR"/>
        <result property="cityCode" column="city_code" jdbcType="VARCHAR"/>
        <result property="cityName" column="city_name" jdbcType="VARCHAR"/>
        <result property="countyCode" column="county_code" jdbcType="VARCHAR"/>
        <result property="countyName" column="county_name" jdbcType="VARCHAR"/>
        <result property="townCode" column="town_code" jdbcType="VARCHAR"/>
        <result property="townName" column="town_name" jdbcType="VARCHAR"/>
        <result property="valligeCode" column="vallige_code" jdbcType="VARCHAR"/>
        <result property="valligeName" column="vallige_name" jdbcType="VARCHAR"/>
        <result property="villagerGroupCode" column="villager_group_code" jdbcType="VARCHAR"/>
        <result property="villagerGroupName" column="villager_group_name" jdbcType="VARCHAR"/>
        <result property="sjdwc" column="sjdwc" jdbcType="NUMERIC"/>
        <result property="bjdwc" column="bjdwc" jdbcType="NUMERIC"/>
        <result property="ljwc" column="ljwc" jdbcType="NUMERIC"/>
        <result property="wcrq" column="wcrq" jdbcType="VARCHAR"/>
        <result property="zt" column="zt" jdbcType="INTEGER"/>
        <result property="sjgldwxzqhdm" column="sjgldwxzqhdm" jdbcType="VARCHAR"/>
        <result property="cjsj" column="cjsj" jdbcType="TIMESTAMP"/>
        <result property="bz" column="bz" jdbcType="VARCHAR"/>
        <result property="sh" column="sh" jdbcType="INTEGER"/>
        <result property="shsj" column="shsj" jdbcType="TIMESTAMP"/>
        <result property="shrId" column="shr_id" jdbcType="VARCHAR"/>
        <result property="shrXm" column="shr_xm" jdbcType="VARCHAR"/>
        <result property="cjrId" column="cjr_id" jdbcType="VARCHAR"/>
        <result property="cjrXm" column="cjr_xm" jdbcType="VARCHAR"/>
        <result property="zhxgsj" column="zhxgsj" jdbcType="TIMESTAMP"/>
        <result property="zhxgrId" column="zhxgr_id" jdbcType="VARCHAR"/>
        <result property="zhxgrXm" column="zhxgr_xm" jdbcType="VARCHAR"/>
        <result property="sc" column="sc" jdbcType="INTEGER"/>
        <result property="scsj" column="scsj" jdbcType="TIMESTAMP"/>
        <result property="scrId" column="scr_id" jdbcType="VARCHAR"/>
        <result property="scrXm" column="scr_xm" jdbcType="VARCHAR"/>
        <result property="fjid" column="fjid" jdbcType="INTEGER"/>
    </resultMap>
    
    <select id="getYmazssjdEditDataFromLjywczdymtz" resultType="java.lang.Double">
        select
            nvl(
                sum( ljwc ),
                0
            ) as s
        from
            d_slgcwcymaztz
        where
            nvl(
                sc,
                0
            )= 0
          and ssslgcjbxx_id =#{gcid}
          and nd =#{nd}
          and jddm =#{bbqs}
    </select>
    
    <select id="getSlgcwcymaztzqkPageList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.ymazgl.SlgcwcymaztzqkPageListVo">
        select row_number() over(order by gcmc) rowpx, a.*
        from (
        select distinct tz.id id,
        (
        select gcmc
        from d_slgcjbqk_gx
        where id = tz.ssslgcjbxx_id
        ) gcmc,
        concat(concat('附件（',get_attach_num_bykeystr('d_slgcwcymaztz','fj',fjid)),'）') fjCount,
        tz.nd nd,
        tz.jdmc jdmc,
        (
        case when tz.province_code is not null then
        (select name from divisions where code = tz.province_code)
        else '' end
        ) provinceName,
        (
        case when tz.city_code is not null then
        (select name from divisions where code = tz.city_code)
        else '' end
        ) cityName,
        (
        case when tz.county_code is not null then
        (select name from divisions where code = tz.county_code)
        else '' end
        ) countyName,
        tz.fjid fjid,
        tz.ssslgcjbxx_id ssslgcjbxxId,
        tz.ljwc ljwc,
        tz.bjdwc bjdwc,
        tz.sjdwc sjdwc,
        tz.sh sh
        from d_slgcwcymaztz tz
        where coalesce(sc, 0) = 0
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
            and nd = #{bo.nd}
        </if>
        <if test="bo.jddm != null and bo.jddm != ''">
            and jddm = #{bo.jddm}
        </if>
        <if test="bo.gcmc != null and bo.gcmc != ''">
            and exists (
            select 1 from d_slgcjbqk_gx
            where id = tz.ssslgcjbxx_id
            and gcmc like concat('%', #{bo.gcmc}, '%')
            )
        </if>
        ) a
    </select>
    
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
    
    <select id="getQuarterSelectList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.ymazgl.QuarterSelectVo">
        select '' as jddm, '全部' as jdmc
        union all
        select '1' as jddm, '第一季度' as jdmc
        union all
        select '2' as jddm, '第二季度' as jdmc
        union all
        select '3' as jddm, '第三季度' as jdmc
        union all
        select '4' as jddm, '第四季度' as jdmc
    </select>
    
    <select id="getAddSelectList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.ymazgl.AddQuarterSelectVo">
        select '1' as jddm, '第一季度' as jdmc
        union all
        select '2' as jddm, '第二季度' as jdmc
        union all
        select '3' as jddm, '第三季度' as jdmc
        union all
        select '4' as jddm, '第四季度' as jdmc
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
    
    <select id="getSysLogList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.ymazgl.SysLogListVo">
        SELECT act_str as actStr FROM SYS_LOG
        WHERE
            region_code = (SELECT region_code FROM base_user_db1 WHERE id = #{loginUserId})
        AND unit_code = (SELECT unitno FROM base_user_db1 WHERE id = #{loginUserId})
        AND
            data_table = #{bo.dataTable}
    </select>
    
    <select id="getZttzwcqkcxList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.ymazgl.ZttzwcqkcxVo">
        SELECT
                tz.id,
                tz.ssslgcjbxx_id,
                (
                SELECT gcmc
                FROM d_slgcjbqk_gx
                WHERE id = tz.ssslgcjbxx_id
                ) gcmc,
                tz.province_code,
                tz.city_code,
                tz.county_code,
                tz.nd,
                tz.jddm,
                (tz.ljwc-tz.bjdwc) sjdwc,
                tz.bjdwc,
                tz.ljwc,
                tz.sh,
                tz.bz
        FROM d_slgcwcymaztz tz
        WHERE id=#{id}
    </select>
    
    <select id="loadGcjbxxandljwcPageList" resultType="com.detech.dems.gxskym.ymaz.vo.ymaz.ymazgl.GcjbxxandljwcPageListVo">
        select * from (select
        gc.id,
        gc.d_slgcymazgh_id,
        gc.d_slgcjbqk_id,
        gc.gcmc,
        gc.longitude,
        gc.latitude,
        case
        gc.sfwskgc
        when 1 then '是'
        when 0 then '否'
        else ''
        end sfwskgc,
        to_char(gc.cbsjpfsj,'YYYY-MM-DD') cbsjpfsj,
        gc.cbsjpfdwmc,
        gc.sksjzkr,
        gc.gcjtztz,
        gc.zdymtz,
        to_char(gc.gckgsj,'YYYY-MM-DD') gckgsj,
        to_char(gc.gcjhwgsj,'YYYY-MM-DD') gcjhwgsj,
        to_char(gc.jhwcymbqsj,'YYYY-MM-DD') jhwcymbqsj,
        case
        gc.zxgcztdm
        when 1 then '在建'
        when 2 then '已建'
        else ''
        end zxgcztdm,
        gc.sjgldwxzqhdm,
        gc.bz,
        gc.jsjddm,
        gc.jsjd,
        case
        gc.sfzdslxm
        when 1 then '是'
        when 0 then '否'
        else ''
        end sfzdslxm,
        case
        gc.sfzzqzjgl
        when 1 then '是'
        when 0 then '否'
        else ''
        end sfzzqzjgl,
        gc.jsddqydm,
        gc.jsddqy,
        case
        gc.gm
        when 1 then '大型'
        when 2 then '中型'
        when 3 then '小型'
        when 4 then '其他'
        else ''
        end gm,
        to_char(gc.fbtjlsj,'YYYY-MM-DD') fbtjlsj,
        gc.fbtjlwh,
        gc.zjrl,
        gc.zcxsw,
        gc.npjfdl,
        gc.gq,
        gc.gcxzxsn,
        gc.xmfr,
        gc.sjdw,
        gc.ymazpgdw,
        gc.sfnrhf,
        gc.nrhfnd,
        gc.fqfcrs,
        gc.cjsj,
        gc.cjr_id,
        gc.cjr_xm,
        gc.zhxgsj,
        gc.zhxgr_id,
        gc.zhxgr_xm,
        gc.sc,
        gc.scsj,
        gc.scr_id,
        gc.scr_xm,
        gc.is_bs,
        gc.zdsjqymc,
        gc.zdsjqydm,
        gc.xxdz,
        case
        gc.sffbtjl
        when 1 then '是'
        when 2 then '否'
        else ''
        end sffbtjl,
        gc.tjlfjid,
        gc.xmkyspwjid,
        gc.xmcsspwjid,
        gc.swtcxzscfjid,
        gc.ymazghdgscfjid,
        gc.ymazghshfjid,
        gc.check_status,
        gc.check_date,
        gh.ghspn,
        gh.zdmj,
        gh.ccfwmj,
        gh.zdymbctz,
        gh.ghbqazrs,
        gh.ghscazrs,
        gh.qznyscazrs,
        gh.qzfnyscazrs2,
        gh.qzcxbcazrs,
        gh.zdsjqydm as ghzdsjqydm,
        gh.zdsjqymc as ghzdsjqymc,
        zj.*,
        concat(
        concat(
        '附件（',
        get_attach_num_bykeystr(
        'd_slgcjbqk_gx',
        'tjlfj',
        gc.tjlfjid
        )
        ),
        '）'
        ) attachTjlfjNum,
        concat(
        concat(
        '附件（',
        get_attach_num_bykeystr(
        'd_slgcjbqk_gx',
        'xmkyspwj',
        gc.xmkyspwjid
        )
        ),
        '）'
        ) attachXmkyspwjNum,
        concat(
        concat(
        '附件（',
        get_attach_num_bykeystr(
        'd_slgcjbqk_gx',
        'xmcsspwj',
        gc.xmcsspwjid
        )
        ),
        '）'
        ) attachXmcsspwjNum,
        concat(
        concat(
        '附件（',
        get_attach_num_bykeystr(
        'd_slgcjbqk_gx',
        'swtcxzscfj',
        gc.swtcxzscfjid
        )
        ),
        '）'
        ) attachSwtcxzscfjNum,
        concat(
        concat(
        '附件（',
        get_attach_num_bykeystr(
        'd_slgcjbqk_gx',
        'ymazghdgscfj',
        gc.ymazghdgscfjid
        )
        ),
        '）'
        ) attachYmazghdgscfjNum,
        concat(
        concat(
        '附件（',
        get_attach_num_bykeystr(
        'd_slgcjbqk_gx',
        'ymazghshfj',
        gc.ymazghshfjid
        )
        ),
        '）'
        ) attachYmazghshfjNum,
        gc.gclx,
        -- 添加ljwc字段
        COALESCE(tz_summary.ljwc, 0) as ljwc
        from d_slgcjbqk_gx gc
        left join d_slgcymazgh gh on gh.ssslgcjbxx_id = gc.id
        left join(
        select * from
        (select ssslgcjbxx_id,zjlxdm,tzje from d_slgczdymtzfxzj) PIVOT(sum( tzje ) for zjlxdm
        in(1 as ncymazbcf,2 as cjzqjbcf,3 as gyqyqjbcf,4 as zyxmhfgjbcf,5 as fhgcf,6 as kdqlf,7 as qtfy,8 as ybf,9 as ygsf))
        ) zj on zj.ssslgcjbxx_id = gc.id
        -- 添加ljwc的LEFT JOIN
        LEFT JOIN (
        select
        tz.ssslgcjbxx_id,
        max(tz.ljwc) as ljwc
        from d_slgcwcymaztz tz
        where coalesce(tz.sc, 0) = 0 and tz.ssslgcjbxx_id is not null
        group by tz.ssslgcjbxx_id
        ) tz_summary ON gc.id = tz_summary.ssslgcjbxx_id
        <if test="bo.jsddqy != null and bo.jsddqy != ''">
            INNER JOIN(
            SELECT DISTINCT ssslgcjbxx_id FROM d_slgcjszd WHERE lx = 1
            <if test="jsqyJb == '3'.toString()">
                and sjsdm = #{bo.jsddqy}
            </if>
            <if test="jsqyJb == '4'.toString()">
                and sjxdm = #{bo.jsddqy}
            </if>
            <if test="jsqyJb == '5'.toString()">
                and sjxzdm = #{bo.jsddqy}
            </if>
            <if test="jsqyJb == '6'.toString()">
                and sjcwdm = #{bo.jsddqy}
            </if>
            ) zd ON gc.id = zd.ssslgcjbxx_id
        </if>
        where nvl(gc.sc,0) = 0
        <if test="jb == '3'.toString()">
            AND gh.zdsjqydm LIKE CONCAT('%',#{code}, '%')
        </if>
        <if test="jb == '4'.toString()">
            AND gh.zdsjqydm LIKE CONCAT('%',#{code}, '%')
        </if>
        <if test="bo.gcmc != null and bo.gcmc != ''">
            AND gc.gcmc LIKE CONCAT('%',#{bo.gcmc}, '%')
        </if>
        <if test="bo.jsjd != null and bo.jsjd != 0">
            AND gc.jsjddm = #{bo.jsjd}
        </if>
        <if test="bo.zxgcztdm != null and bo.zxgcztdm != 0">
            AND gc.zxgcztdm = #{bo.zxgcztdm}
        </if>
        <if test="bo.sfzdslxm != null and bo.sfzdslxm != 99">
            AND gc.sfzdslxm = #{bo.sfzdslxm}
        </if>
        <if test="bo.sfwskgc != null and bo.sfwskgc != 99">
            AND gc.sfwskgc = #{bo.sfwskgc}
        </if>
        <if test="bo.sfzzqzjgl != null and bo.sfzzqzjgl != 99">
            AND gc.sfzzqzjgl = #{bo.sfzzqzjgl}
        </if>
        <if test="bo.gm != null and bo.gm != 0">
            AND gc.gm = #{bo.gm}
        </if>
        <if test="bo.fbtjlsjStart != null">
            AND gc.fbtjlsj >= #{bo.fbtjlsjStart}
        </if>
        <if test=" bo.fbtjlsjEnd != null">
            AND (gc.fbtjlsj-1) <![CDATA[ < ]]> #{bo.fbtjlsjEnd}
        </if>
        <if test="bo.cbsjpfsjStart != null">
            AND gc.cbsjpfsj >= #{bo.cbsjpfsjStart}
        </if>
        <if test=" bo.cbsjpfsjEnd != null">
            AND (gc.cbsjpfsj-1) <![CDATA[ < ]]> #{bo.cbsjpfsjEnd}
        </if>
        <if test="bo.cbsjpfdwmc != null and bo.cbsjpfdwmc != ''">
            AND gc.cbsjpfdwmc LIKE CONCAT('%',#{bo.cbsjpfdw}, '%')
        </if>
        <if test="bo.gckgsjStart != null">
            AND gc.gckgsj >= #{bo.gckgsjStart}
        </if>
        <if test="bo.gckgsjEnd != null">
            AND (gc.gckgsj-1) <![CDATA[ < ]]> #{bo.gckgsjEnd}
        </if>
        <if test="bo.gcjhwgsjStart != null">
            AND gc.gcjhwgsj >= #{bo.gcjhwgsjStart}
        </if>
        <if test="bo.gcjhwgsjEnd != null">
            AND (gc.gcjhwgsj-1) <![CDATA[ < ]]> #{bo.gcjhwgsjEnd}
        </if>
        <if test="bo.xmfr != null and bo.xmfr != ''">
            AND gc.xmfr LIKE CONCAT('%',#{bo.xmfr}, '%')
        </if>
        <if test="bo.jhwcymbqsjStart != null">
            AND gc.jhwcymbqsj >= #{bo.jhwcymbqsjStart}
        </if>
        <if test="bo.jhwcymbqsjEnd != null">
            AND (gc.jhwcymbqsj-1) <![CDATA[ < ]]> #{bo.jhwcymbqsjEnd}
        </if>
        <if test="bo.ymazjdpgdw != null and bo.ymazjdpgdw != ''">
            AND gc.ymazpgdw LIKE CONCAT('%',#{bo.ymazjdpgdw}, '%')
        </if>
        <if test="bo.sjdw != null and bo.sjdw != ''">
            AND gc.sjdw LIKE CONCAT('%',#{bo.sjdw}, '%')
        </if>
        order by gc.cjsj desc)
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
    
    <select id="findMaxNdJd" resultType="com.detech.dems.gxskym.ymaz.entity.DSlgcwcymaztzEntity">
        SELECT
            nd,
            MAX(jddm) AS jddm
        FROM d_slgcwcymaztz
        WHERE ssslgcjbxx_id = #{ssslgcjbxxId}
          AND province_code = #{provinceCode}
          AND city_code = #{cityCode}
          AND county_code = #{countyCode}
          AND nd = (
            SELECT MAX(nd)
            FROM d_slgcwcymaztz
            WHERE ssslgcjbxx_id = #{ssslgcjbxxId}
              AND province_code = #{provinceCode}
              AND city_code = #{cityCode}
              AND county_code = #{countyCode}
        )
        GROUP BY nd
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