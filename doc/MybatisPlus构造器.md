`QueryWrapper` 和 `LambdaQueryWrapper` 是 [MyBatis-Plus](https://zhida.zhihu.com/search?content_id=260256958&content_type=Article&match_order=1&q=MyBatis-Plus&zd_token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJ6aGlkYV9zZXJ2ZXIiLCJleHAiOjE3ODMzMzQwNTUsInEiOiJNeUJhdGlzLVBsdXMiLCJ6aGlkYV9zb3VyY2UiOiJlbnRpdHkiLCJjb250ZW50X2lkIjoyNjAyNTY5NTgsImNvbnRlbnRfdHlwZSI6IkFydGljbGUiLCJtYXRjaF9vcmRlciI6MSwiemRfdG9rZW4iOm51bGx9.FX1fdO0x4RHp0IzomnpNnL5_8uV5GD8zEgHlITxd_lA&zhida_source=entity) 提供的两个非常重要的查询构造器，用于**构建[动态 SQL](https://zhida.zhihu.com/search?content_id=260256958&content_type=Article&match_order=1&q=动态+SQL&zd_token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJ6aGlkYV9zZXJ2ZXIiLCJleHAiOjE3ODMzMzQwNTUsInEiOiLliqjmgIEgU1FMIiwiemhpZGFfc291cmNlIjoiZW50aXR5IiwiY29udGVudF9pZCI6MjYwMjU2OTU4LCJjb250ZW50X3R5cGUiOiJBcnRpY2xlIiwibWF0Y2hfb3JkZXIiOjEsInpkX3Rva2VuIjpudWxsfQ.O471zr5vQ-3Wkk3oHHqZIP1tC0ZaORQGoLN86OagqWk&zhida_source=entity) 查询条件**，常用于与数据库进行交互时构造 `WHERE` 条件。

一、QueryWrapper 简介

```text
QueryWrapper<User> queryWrapper = new QueryWrapper<>();
queryWrapper.eq("name", "张三")
             .ge("age", 18)
             .like("email", "qq.com");
```

这会生成如下 SQL 片段（伪 SQL）：

```mysql
WHERE name = '张三' AND age >= 18 AND email LIKE '%qq.com%'
```

| 方法名                                                 | 含义              |
| ------------------------------------------------------ | ----------------- |
| eq(String column, Object value)                        | 等于 =            |
| ne(String column, Object value)                        | 不等于 !=         |
| gt(String column, Object value)                        | 大于 >            |
| ge(String column, Object value)                        | 大于等于 >=       |
| lt(String column, Object value)                        | 小于 <            |
| le(String column, Object value)                        | 小于等于 <=       |
| like(String column, Object value)                      | 模糊匹配 %value%  |
| in(String column, Collection<?> values)                | in 查询           |
| isNull(String column)                                  | 判断字段为 NULL   |
| isNotNull(String column)                               | 判断字段不为 NULL |
| orderByAsc(String column) / orderByDesc(String column) | 排序              |

二、LambdaQueryWrapper 简介

- 使用 **Lambda 表达式**引用字段名，避免硬编码字段名（列名），提高类型安全性。
- 编译期即可检查字段是否存在，防止拼写错误。
- 更加直观和简洁。

```text
LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
lambdaQueryWrapper.eq(User::getName, "李四")
                   .ge(User::getAge, 20)
                   .like(User::getEmail, "163.com");
```

等价于上面的 `QueryWrapper`，但更安全、更优雅。

## 对比总结

| 特性            | QueryWrapper       | LambdaQueryWrapper                 |
| --------------- | ------------------ | ---------------------------------- |
| 是否使用 Lambda | ❌ 否               | ✅ 是                               |
| 字段是否强类型  | ❌ 字符串表示字段名 | ✅ 使用方法引用来指定字段           |
| 是否易出错      | ✅ 容易拼写错误     | ❌ 编译期可检测字段错误             |
| 可读性          | 一般               | 更好                               |
| 推荐使用场景    | 快速构造简单查询   | 推荐在项目中广泛使用，尤其大型项目 |