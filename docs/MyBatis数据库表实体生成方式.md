## 一、保存路径
* 数据库表实体：生成在本模块主包路径的entity包之下
* Mapper对象：生成在本模块主包路径的mapper包之下
* Mapper.xml：生成在本模块resource目录的mapper文件夹下，mapper之下不再新建子文件夹

## 二、生成方式：使用EasyCode插件生成
* 1.安装IDEA插件《EasyCode》
* 2.新增EasyCode模板：File->Setting->Other Settings->EasyCode->Template，点击+号创建新的模板
* 3.需要创建三个模板，分别对应数据库实体entity、Mapper对象、Mapper.xml

## 三、模板内容
* 1.数据库实体entity

Getter、Setter

```
##引入宏定义
$!{define.vm}
##使用宏定义设置回调（保存位置与文件后缀）
#save("/entity", ".java")
##使用宏定义设置包后缀
#setPackageSuffix("entity")
##定义初始变量
#set($tableName = $tool.append($tableInfo.name, "Entity"))
$!callback.setFileName($tool.append($tableName, ".java"))
##使用全局变量实现默认包导入
$!{autoImport.vm}

import lombok.Data;
import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

##使用宏定义实现类注释信息
@TableName(value = "$!{tableInfo.obj.name}" )
@Schema(description = "$!{tableInfo.comment}")
public class $!{tableInfo.name}Entity implements Serializable {
    private static final long serialVersionUID = $!tool.serial();
    
#foreach($column in $tableInfo.pkColumn)
    #if(${column.comment})
    /**
     * ${column.comment}
     */
    #end
    @Schema(description = "$column.comment",name="$column.name",implementation = $!{tool.getClsNameByFullName($column.type)}.class)
    @TableId
    private $!{tool.getClsNameByFullName($column.type)} $!{column.name};
#end
#foreach($column in $tableInfo.otherColumn)
    #if(${column.comment})
    /**
     * ${column.comment}
     */
    #end
    @Schema(description = "$column.comment",name="$column.name",implementation = $!{tool.getClsNameByFullName($column.type)}.class)
    private $!{tool.getClsNameByFullName($column.type)} $!{column.name};
#end

#foreach($column in $tableInfo.fullColumn)
##使用宏定义实现get,set方法
#getSetMethod($column)
#end

}
```
Lombok

```
##引入宏定义
$!{define.vm}
##使用宏定义设置回调（保存位置与文件后缀）
#save("/entity", ".java")
##使用宏定义设置包后缀
#setPackageSuffix("entity")
##定义初始变量
#set($tableName = $tool.append($tableInfo.name, "Entity"))
$!callback.setFileName($tool.append($tableName, ".java"))
##使用全局变量实现默认包导入
$!{autoImport.vm}
import lombok.Data;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;

##使用宏定义实现类注释信息
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "$!{tableInfo.obj.name}" )
@Schema(description = "$!{tableInfo.comment}")
public class $!{tableInfo.name}Entity implements Serializable {

    private static final long serialVersionUID = $!tool.serial();
    
#foreach($column in $tableInfo.pkColumn)
    #if(${column.comment})
    /**
     * ${column.comment}
     */
    #end
    @Schema(description = "$column.comment",name="$column.name",implementation = $!{tool.getClsNameByFullName($column.type)}.class)
    @TableId
    private $!{tool.getClsNameByFullName($column.type)} $!{column.name};
#end
#foreach($column in $tableInfo.otherColumn)
    #if(${column.comment})
    /**
     * ${column.comment}
     */
    #end
    @Schema(description = "$column.comment",name="$column.name",implementation = $!{tool.getClsNameByFullName($column.type)}.class)
    private $!{tool.getClsNameByFullName($column.type)} $!{column.name};
#end
}
```

* 2.Mapper对象

```
##引入宏定义
$!{define.vm}
##使用宏定义设置回调（保存位置与文件后缀）
#save("/mapper", ".java")
##使用宏定义设置包后缀
#setPackageSuffix("mapper")
##设置保存名称与保存位置
$!callback.setFileName($tool.append($!{tableInfo.name}, "Mapper.java"))
import org.apache.ibatis.annotations.Mapper;
import com.example.common.mybatisPlus.mapper.BaseMapperPlus;
import $!{tableInfo.savePackageName}.entity.$!{tableInfo.name}Entity;

@Mapper
public interface $!{tableInfo.name}Mapper extends BaseMapperPlus<$!{tableInfo.name}Mapper, $!{tableInfo.name}Entity> {

}
```
* 3.Mapper.xml

映射

```
##引入mybatis支持
$!{mybatisSupport.vm}

##设置保存名称与保存位置
$!callback.setFileName($tool.append($!{tableInfo.name}, "Mapper.xml"))

##拿到主键
#if(!$tableInfo.pkColumn.isEmpty())
    #set($pk = $tableInfo.pkColumn.get(0))
#end

<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="$!{tableInfo.savePackageName}.mapper.$!{tableInfo.name}Mapper">

    <resultMap type="$!{tableInfo.savePackageName}.entity.$!{tableInfo.name}Entity" id="$!{tableInfo.name}Map">
#foreach($column in $tableInfo.fullColumn)
        <result property="$!column.name" column="$!column.obj.name" jdbcType="$!column.ext.jdbcType"/>
#end
    </resultMap>

</mapper>
```

无映射

```
##引入mybatis支持
$!{mybatisSupport.vm}

##设置保存名称与保存位置
$!callback.setFileName($tool.append($!{tableInfo.name}, "Mapper.xml"))

##拿到主键
#if(!$tableInfo.pkColumn.isEmpty())
    #set($pk = $tableInfo.pkColumn.get(0))
#end

<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="$!{tableInfo.savePackageName}.mapper.$!{tableInfo.name}Mapper">

</mapper>
```

- 4.Service接口

```
##定义初始变量
#set($tableName = $tool.append($tableInfo.name, "Service"))
##设置回调
$!callback.setFileName($tool.append($tableName, ".java"))
$!callback.setSavePath($tool.append($tableInfo.savePath, "/service"))

##拿到主键
#if(!$tableInfo.pkColumn.isEmpty())
    #set($pk = $tableInfo.pkColumn.get(0))
#end

#if($tableInfo.savePackageName)package $!{tableInfo.savePackageName}.#{end}service;

/**
 * $!{tableInfo.comment}($!{tableInfo.name})表服务接口
 *
 * @author 黄家力
 * @since $!time.currTime()
 */
public interface $!{tableName} {

}
```

- 5.Service实现

```
##定义初始变量
#set($tableName = $tool.append($tableInfo.name, "ServiceImpl"))
##设置回调
$!callback.setFileName($tool.append($tableName, ".java"))
$!callback.setSavePath($tool.append($tableInfo.savePath, "/service/impl"))

##拿到主键
#if(!$tableInfo.pkColumn.isEmpty())
    #set($pk = $tableInfo.pkColumn.get(0))
#end

#if($tableInfo.savePackageName)package $!{tableInfo.savePackageName}.#{end}service.impl;

import $!{tableInfo.savePackageName}.entity.$!{tableInfo.name}Entity;
import $!{tableInfo.savePackageName}.mapper.$!{tableInfo.name}Mapper;
import $!{tableInfo.savePackageName}.service.$!{tableInfo.name}Service;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;

/**
 * $!{tableInfo.comment}($!{tableInfo.name})表服务实现类
 *
 * @author 黄家力
 * @since $!time.currTime()
 */
@Service("$!tool.firstLowerCase($!{tableInfo.name})Service")
@Transactional
public class $!{tableName} implements $!{tableInfo.name}Service {

    @Resource
    private $!{tableInfo.name}Mapper $!tool.firstLowerCase($!{tableInfo.name})Mapper;

    
}
```

- 6.Controller

```
##定义初始变量
#set($tableName = $tool.append($tableInfo.name, "Controller"))
##设置回调
$!callback.setFileName($tool.append($tableName, ".java"))
$!callback.setSavePath($tool.append($tableInfo.savePath, "/controller"))
##拿到主键
#if(!$tableInfo.pkColumn.isEmpty())
    #set($pk = $tableInfo.pkColumn.get(0))
#end

#if($tableInfo.savePackageName)package $!{tableInfo.savePackageName}.#{end}controller;

import $!{tableInfo.savePackageName}.entity.$!{tableInfo.name}Entity;
import $!{tableInfo.savePackageName}.service.$!{tableInfo.name}Service;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * $!{tableInfo.comment}($!{tableInfo.name})表控制层
 *
 * @author 黄家力
 * @since $!time.currTime()
 */
@RestController
@RequestMapping("$!tool.firstLowerCase($tableInfo.name)")
@Tag(name = "", description = "")
public class $!{tableName} {

    @Autowired
    private $!{tableInfo.name}Service $!tool.firstLowerCase($tableInfo.name)Service;

    
}
```

## 四、数据类型映射

在生成数据库表的Java实体Entity时，EasyCode插件会按照数据类型映射关系表进行匹配，我们需要在File -> Settings -> Other Settings -> EasyCode -> Type Mapper 中进行配置。
* 1.点击Group Name右边的+号，新建一组映射表，输入名称：人大金仓数据库
* 2.按下表依次输入映射关系，完成后点击 Apply -> OK

| matchType | columnType               | javaType                |
| --------- | ------------------------ |-------------------------|
| REGEX     | ```varchar(\(\d+\))?```  | java.lang.String        |
| REGEX     | ```varchar2(\(\d+\))?``` | java.lang.String        |
| REGEX     | ```bpchar(\(\d+\))?```   | java.lang.String        |
| REGEX     | ```date(\(\d+\))?```     | java.util.Date          |
| REGEX     | ```int2(\(\d+\))?```     | java.lang.Integer       |
| REGEX     | ```int4(\(\d+\))?```     | java.lang.Long          |
| REGEX     | ```int8(\(\d+\))?```     | java.lang.Long          |
| REGEX     | ```numeric(\(\d+\))?```  | java.lang.Double        |
| REGEX     | ```datetime(\(.*\))```   | java.time.LocalDateTime |
| ORDINARY  | ```char(1)```            | java.lang.String        |
| ORDINARY  | ```number(*)```          | java.lang.Integer       |
| ORDINARY  | ```int(11)```            | java.lang.Integer       |
| ORDINARY  | ```datetime```           | java.time.LocalDateTime |

MySQL数据库

| matchType | columnType               | javaType                |
| --------- | ------------------------ |-------------------------|
| REGEX     | ```varchar(\(\d+\))?```  | java.lang.String        |
| REGEX     | ```varchar2(\(\d+\))?``` | java.lang.String        |
| REGEX     | ```bpchar(\(\d+\))?```   | java.lang.String        |
| REGEX     | ```date(\(\d+\))?```     | java.util.Date          |
| REGEX     | ```int2(\(\d+\))?```     | java.lang.Integer       |
| REGEX     | ```int4(\(\d+\))?```     | java.lang.Long          |
| REGEX     | ```int8(\(\d+\))?```     | java.lang.Long          |
| REGEX     | ```numeric(\(\d+\))?```  | java.lang.Double        |
| REGEX     | ```datetime(\(.*\))```   | java.time.LocalDateTime |
| ORDINARY  | ```char(1)```            | java.lang.String        |
| ORDINARY  | ```number(*)```          | java.lang.Integer       |
| ORDINARY  | ```int(11)```            | java.lang.Integer       |
| ORDINARY  | ```datetime```           | java.time.LocalDateTime |
| ORDINARY  | ```date```               | java.util.Date          |
| ORDINARY  | ```time```               | java.util.Date          |
| ORDINARY  | ```timestamp```          | java.util.Date          |
| REGEX     | ```char(\(\d+\))?```     | java.lang.String        |
| REGEX     | ```int(\(\d+\))?```      | java.lang.Integer       |
| ORDINARY  | ```text```               | java.lang.String        |
| ORDINARY  | ```bigint```             | java.lang.Long          |

南大通用数据库8s

| matchType | columnType                              | javaType          |
| --------- | --------------------------------------- | ----------------- |
| REGEX     | ```lvarchar(\(\d+\))?```                | java.lang.String  |
| REGEX     | ```varchar(\(\d+\))?```                 | java.lang.String  |
| REGEX     | ```varchar2(\(\d+\))?```                | java.lang.String  |
| REGEX     | ```nvarchar(\(\d+\))?```                | java.lang.String  |
| REGEX     | ```nvarchar2(\(\d+\))?```               | java.lang.String  |
| REGEX     | ```nchar(\(\d+\))?```                   | java.lang.String  |
| REGEX     | ```int8(\(\d+\))?```                    | java.lang.Long    |
| REGEX     | ```number(\(\d+\))```                   | java.lang.Integer |
| REGEX     | ```number(\(\d+,\d+\))```               | java.lang.Double  |
| REGEX     | ```money(\(\d+\))?```                   | java.lang.Double  |
| REGEX     | ```float(\(\d+\))?```                   | java.lang.Float   |
| REGEX     | ```smallfloat(\(\d+\))?```              | java.lang.Float   |
| REGEX     | ```datetime YEAR TO SECOND(\(\d+\))?``` | java.util.Date    |
| ORDINARY  | ```decimal(1)```                        | java.lang.Integer |
| ORDINARY  | ```decimal(16)```                       | java.lang.Long    |
| REGEX     | ```decimal(\(\d+\))?```                 | java.lang.Long    |
| REGEX     | ```decimal(\(\d+,0\))```                | java.lang.Long    |
| REGEX     | ```decimal(\(\d+,255\))```              | java.lang.Long    |
| REGEX     | ```decimal(\(\d+,\d+\))```              | java.lang.Double  |
| ORDINARY  | ```timestamp```                         | java.util.Date    |
| REGEX     | ```char(\(\d+\))?```                    | java.lang.String  |
| REGEX     | ```integer(\(\d+\))?```                 | java.lang.Integer |
| REGEX     | ```smallint(\(\d+\))?```                | java.lang.Integer |
| ORDINARY  | ```text```                              | java.lang.String  |
| ORDINARY  | ```text(max)```                         | java.lang.String  |
| ORDINARY  | ```clob```                              | java.lang.String  |
| ORDINARY  | ```character varying(\(\d+\))?```       | java.lang.String  |
| ORDINARY  | ```bigint(\(\d+\))?```                  | java.lang.Long    |
| ORDINARY  | ```boolean```                           | java.util.Boolean |
| ORDINARY  | ```serial```                            | java.lang.Long    |
| ORDINARY  | ```DATETIME YEAR TO FRACTION(25)```     | java.util.Date    |

## 五、修改get\set的宏定义
![img.png](img/easycode_getset定义.png)
```
##定义GET，SET方法的宏定义，调用方式：#getSetMethod($column)
#macro(getSetMethod $column)
    #set($fieldName = $column.name)
    
    #if($fieldName.length() >= 2)
        #set($firstChar = $fieldName.substring(0,1))
        #set($secondChar = $fieldName.substring(1,2))
        
        #if($firstChar.matches("[a-z]") && $secondChar.matches("[A-Z]"))
            #set($methodName = $fieldName)
        #else
            #set($methodName = $tool.firstUpperCase($fieldName))
        #end
    #else
        #set($methodName = $tool.firstUpperCase($fieldName))
    #end

    public $!{tool.getClsNameByFullName($column.type)} get$!{methodName}() {
        return $!{fieldName};
    }

    public void set$!{methodName}($!{tool.getClsNameByFullName($column.type)} $!{fieldName}) {
        this.$!{fieldName} = $!{fieldName};
    }
#end
```

## 六、生成操作过程
* 1.在IDEA的Database视图中，选择一个或多个表，右键弹出菜单，选择EasyCode -> Generate Code
* 2.Entity、Mapper生成：选择Package、Path为entity和mapper的父级目录，Template同时选择实体模板和mapper模板，当选择多个表时，勾选【统一配置】，点击OK
* 3.Mapper.xml生成：选择Package为entity和mapper的父级目录，选择Path为resources\mapper目录，Template选择mapper.xml模板，当选择多个表时，勾选【统一配置】，点击OK
