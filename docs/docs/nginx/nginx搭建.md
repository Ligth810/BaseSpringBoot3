# BaseSpringBoot3 部署文档（HTTPS 方案）

---

## 一、准备目录结构

```bash
mkdir -p /usr/local/nginx/conf
mkdir -p /usr/local/nginx/cert
mkdir -p /usr/local/nginx/html/BaseSpringBoot3
mkdir -p /usr/local/nginx/log
```

---

## 二、准备 nginx.conf 主配置

如果 fjycxt 或 dxxkxt 已经部署过，`nginx.conf` 和证书都已存在，**这一步可以跳过**。如果还没生成：

```bash
docker run --rm nginx cat /etc/nginx/nginx.conf > /usr/local/nginx/conf/nginx.conf
ls -l /usr/local/nginx/conf/nginx.conf
```

> 确认是**文件**不是目录；如果变成目录，先 `rm -rf` 再重新生成。

---

## 三、准备 BaseSpringBoot3.conf 站点配置

```bash
vi /usr/local/nginx/conf/BaseSpringBoot3.conf
```

内容：

```nginx
# HTTP 跳 HTTPS
server {
    listen 82;
    server_name localhost;
    return 301 https://$host:10000$request_uri;
}

# HTTPS 主站
server {
    listen 445 ssl;
    server_name localhost;

    ssl_certificate     /etc/nginx/cert/local.crt;
    ssl_certificate_key /etc/nginx/cert/local.key;

    location / {
        root   /usr/share/nginx/html/BaseSpringBoot3;
        index  index.html index.htm;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://172.20.10.7:8084/;
        proxy_ssl_verify off;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

> 说明：
> - 容器内 HTTP 监听 `82`，HTTPS 监听 `445`，与 fjycxt 的 80/443、dxxkxt 的 81/444 不冲突。
> - 跳转目标写 `https://$host:10000`，因为容器 445 映射到宿主机 10000。
> - `server_name localhost` 不用改，站点靠端口区分，不靠域名区分。
> - 后端是 HTTP，所以 `proxy_pass http://172.20.10.7:8084/;`；`proxy_ssl_verify off;` 在 HTTP 反代下多余但无害，可保留。
> - 只保留这一套（82 跳转 + 445 ssl），不要同时写 `listen 82` 静态服务，避免端口冲突。

---

## 四、放证书

如果 fjycxt 或 dxxkxt 已部署，证书已在 `/usr/local/nginx/cert/`，**跳过**。否则：

```bash
cp /你的前端项目路径/certs/local.crt /usr/local/nginx/cert/
cp /你的前端项目路径/certs/local.key /usr/local/nginx/cert/
```

---

## 五、放前端打包产物

```bash
cp -a /你的前端项目路径/dist/. /usr/local/nginx/html/BaseSpringBoot3/
```

---

## 六、拉取 nginx 镜像

```bash
docker pull nginx
```

---

## 七、启动容器

```bash
docker rm -f BaseSpringBoot3Nginx 2>/dev/null

docker run -d --restart=always --name BaseSpringBoot3Nginx \
-p 8082:82 -p 10000:445 \
-v /usr/local/nginx/cert:/etc/nginx/cert \
-v /usr/local/nginx/conf/nginx.conf:/etc/nginx/nginx.conf:ro \
-v /usr/local/nginx/conf/BaseSpringBoot3.conf:/etc/nginx/conf.d/BaseSpringBoot3.conf:ro \
-v /usr/local/nginx/html:/usr/share/nginx/html \
-v /usr/local/nginx/log:/var/log/nginx \
nginx
```

说明：
- `-p 8082:82`：HTTP 访问端口，容器内监听 82，自动跳转到 HTTPS
- `-p 10000:445`：HTTPS 访问端口，容器内监听 445
- `-v /usr/local/nginx/html:/usr/share/nginx/html`：挂载整个 html 目录，容器内 `/usr/share/nginx/html/BaseSpringBoot3` 对应宿主机 `/usr/local/nginx/html/BaseSpringBoot3`，与 `root` 一致
- 只挂 `BaseSpringBoot3.conf`，不挂 `default.conf`；镜像自带的默认 `default.conf` 监听 80，与你的 82/445 不冲突
- `:ro` 只读挂载配置

> 如果希望多个站点放在**同一个 Nginx 容器**里（而不是各自独立容器），则不需要新建容器，直接把 `BaseSpringBoot3.conf` 放进已运行容器的 `conf.d` 并追加端口映射即可。但独立容器更简单、互不影响，推荐保持上面做法。

---

## 八、验证

```bash
# 1. 容器在跑
docker ps | grep BaseSpringBoot3Nginx

# 2. 配置语法正确
docker exec -it BaseSpringBoot3Nginx nginx -t

# 3. 容器内能看到前端文件
docker exec -it BaseSpringBoot3Nginx ls /usr/share/nginx/html/BaseSpringBoot3

# 4. 容器内能读到证书
docker exec -it BaseSpringBoot3Nginx ls /etc/nginx/cert
```

访问：

- HTTPS：`https://172.20.10.7:10000/`
- HTTP 会自动跳到 HTTPS：`http://172.20.10.7:8082/`

浏览器提示自签证书不受信任，点"高级" → "继续前往"即可。

---

## 九、更新前端（以后每次重新打包后）

```bash
rm -rf /usr/local/nginx/html/BaseSpringBoot3/*
cp -a /你的前端项目路径/dist/. /usr/local/nginx/html/BaseSpringBoot3/
```

不用重启容器，挂载是实时的，刷新页面即可。

---

## 十、常用排查命令

```bash
docker logs BaseSpringBoot3Nginx                              # 看容器日志
docker exec -it BaseSpringBoot3Nginx cat /var/log/nginx/error.log   # 看 Nginx 错误日志
docker exec -it BaseSpringBoot3Nginx nginx -s reload          # 改完配置后重载
tail -f /usr/local/nginx/log/error.log                        # 宿主机看错误日志
```

---

## 关键点回顾

| 坑                | 原因                                         | 解决                                                         |
| ----------------- | -------------------------------------------- | ------------------------------------------------------------ |
| 端口对不上        | `listen 82/445` 但映射写成 `8082:82/10000:10000` | 映射必须 `-p 8082:82 -p 10000:445`                          |
| 跳转端口错        | `return 301 https://$host$request_uri` 没带端口 | 写 `https://$host:10000$request_uri`                       |
| 403 Forbidden     | `index.html` 在 `dist/` 里，不在 html 根目录 | `cp -a dist/. html/BaseSpringBoot3/`                         |
| 刷新 404          | 缺 `try_files`                               | `try_files $uri $uri/ /index.html;`                          |
| 接口拿不到        | 反代协议/端口不对                            | 后端是 HTTP 用 `http://172.20.10.7:8084/`                    |
| HTTPS 起不来      | 证书没放或路径不对                           | 证书放到 `/usr/local/nginx/cert/`，配置里路径对应            |
| 82 端口冲突       | 同文件里两段 `listen 82`                     | 只保留 82 跳转 + 445 ssl，二选一                             |
| 多一层目录        | 挂载写成 `html/BaseSpringBoot3:/usr/share/nginx/html/` | 挂载整个 `html` 目录：`-v /usr/local/nginx/html:/usr/share/nginx/html` |
| 与其他站点串站    | 多个容器 `server_name` 相同但端口也相同       | 端口不同（82/445 vs 81/444、80/443）即不冲突，无需改 `server_name` |
| 容器名大小写      | Docker 容器名建议小写/统一风格                | 用 `basespringboot3Nginx` 或保持 `BaseSpringBoot3Nginx`，只要一致即可 |

---

按这个流程走，BaseSpringBoot3 从零到 HTTPS 跑通一遍就能复现。以后只需要重复第五步和第九步来更新前端。



# 启用http（BaseSpringBoot3）

改回 HTTP 很简单，**只改 `BaseSpringBoot3.conf`，不用动证书**。

---

## 一、改 `BaseSpringBoot3.conf`

```bash
vi /usr/local/nginx/conf/BaseSpringBoot3.conf
```

内容换成：

```nginx
server {
    listen       82;
    server_name  localhost;

    location / {
        root   /usr/share/nginx/html/BaseSpringBoot3;
        index  index.html index.htm;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://172.20.10.7:8084/;
        proxy_ssl_verify off;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

注意：
- 只保留一个 `listen 82` 的 server 块。
- **不要**留 `listen 445 ssl` 和 `return 301`。
- `/api` 反代后端是 HTTP，所以 `proxy_pass http://172.20.10.7:8084/;`。

---

## 二、重建容器（端口映射改回 82）

```bash
docker rm -f BaseSpringBoot3Nginx

docker run -d --restart=always --name BaseSpringBoot3Nginx -p 8082:82 \
-v /usr/local/nginx/cert:/etc/nginx/cert \
-v /usr/local/nginx/conf/nginx.conf:/etc/nginx/nginx.conf:ro \
-v /usr/local/nginx/conf/BaseSpringBoot3.conf:/etc/nginx/conf.d/BaseSpringBoot3.conf:ro \
-v /usr/local/nginx/html:/usr/share/nginx/html \
-v /usr/local/nginx/log:/var/log/nginx \
nginx
```

> 只映射 `8082:82`，因为现在只监听 82。

---

## 三、验证

```bash
docker ps | grep BaseSpringBoot3Nginx
docker exec -it BaseSpringBoot3Nginx nginx -t
docker exec -it BaseSpringBoot3Nginx ls /usr/share/nginx/html/BaseSpringBoot3
```

访问 `http://172.20.10.7:8082/`。

---

## 如果不想重建容器

如果你当初两个端口都映射了（`-p 8082:82 -p 10000:445`），那不用重建，只改 `BaseSpringBoot3.conf`，然后：

```bash
docker exec -it BaseSpringBoot3Nginx nginx -t
docker exec -it BaseSpringBoot3Nginx nginx -s reload
```

访问 `http://172.20.10.7:8082/` 就行。

---

## 总结

| 项目                  | HTTPS 时                         | 改回 HTTP                      |
| --------------------- | -------------------------------- | ------------------------------ |
| `BaseSpringBoot3.conf` | 两个 server（82 跳转 + 445 ssl） | 一个 server（listen 82）       |
| 容器映射              | `-p 8082:82 -p 10000:445`        | `-p 8082:82`                   |
| 访问                  | `https://172.20.10.7:10000/`     | `http://172.20.10.7:8082/`     |
| 证书                  | 需要                             | 可以留着，不影响               |

改完 `BaseSpringBoot3.conf`，重建容器，访问 `http://172.20.10.7:8082/` 就回到 HTTP 了。