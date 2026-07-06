[MyBatis-Plus](https://zhida.zhihu.com/search?content_id=225370530&content_type=Article&match_order=1&q=MyBatis-Plus&zd_token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJ6aGlkYV9zZXJ2ZXIiLCJleHAiOjE3ODMzMzUzNjQsInEiOiJNeUJhdGlzLVBsdXMiLCJ6aGlkYV9zb3VyY2UiOiJlbnRpdHkiLCJjb250ZW50X2lkIjoyMjUzNzA1MzAsImNvbnRlbnRfdHlwZSI6IkFydGljbGUiLCJtYXRjaF9vcmRlciI6MSwiemRfdG9rZW4iOm51bGx9.6P-wHVv_wUTbyzJzrSR8vtD5JJvPMgmXdp-HfKhAk-Y&zhida_source=entity)是Mybatis的增强工具，在Mybatis的基础上只做增强不做改变。为简化开发而生、提高效率而生

Mapper层的CRUD接口

update

```java
根据whereWrapper  条件，更新记录
int update(@Param("et") T entity, @Param("ew") Wrapper<T> updateWrapper);
```

### 方式一（UpdateWrapper 条件构造器）

```java
// 根据userName修改
UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
updateWrapper.eq("userName","一个肥鲶鱼");

User user = new User();
user.setSex("男");

userMapper.update(user, updateWrapper);
// sql等于是: 
// update user set sex = '男' where userName = '一个肥鲶鱼'
```



### 方式二（适用于少量字段的更新，避免构造实体对象）

```java
UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
updateWrapper.eq("userName","一个肥鲶鱼").set("sex", "男");
userMapper.update(null, updateWrapper);
```



### 方式三（Lamda构造器）

```java
LambdaUpdateWrapper<User> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
lambdaUpdateWrapper.eq(User::getUserName, "一个肥鲶鱼")
		.set(User::getSex, "男")
		.set(User::getAge, 18);
userMapper.update(null, lambdaUpdateWrapper);
```



### updateById

```java
// 根据 ID 修改
int updateById(@Param(Constants.ENTITY) T entity);
```



小例子

```java
// 根据主键id修改数据
User user = new User();
user.setId(1);
user.setUserName("一个肥鲶鱼");
user.setSex("男");
userMapper.updateById(user);
// sql
// update user set user_name = '一个肥鲶鱼', sex = '男' where userName = '一个肥鲶鱼'
```