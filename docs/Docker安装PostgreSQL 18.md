1.拉取镜像
docker pull postgres:18

2.创建数据目录并授权
sudo mkdir -p /home/PostgreSQL/data
sudo chown -R 999:999 /home/PostgreSQL/data
sudo chmod -R 700 /home/PostgreSQL/data

3.启动容器
docker run -d \
--name PostgreSQL \
-p 5432:5432 \
-e POSTGRES_PASSWORD=123456 \
-v /home/PostgreSQL/data:/var/lib/postgresql \
--restart=always \
postgres:18
注意挂载目标是 /var/lib/postgresql，不是 /var/lib/postgresql/data 。

4.验证
docker logs PostgreSQL
看到 database system is ready to accept connections 即就绪。连接测试：