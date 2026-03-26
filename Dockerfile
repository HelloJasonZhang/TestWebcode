# 第一阶段：使用 Maven 镜像编译项目
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 复制 pom.xml 并下载依赖（利用 Docker 缓存）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码并编译
COPY src ./src
RUN mvn clean package -DskipTests -B

# 第二阶段：使用 JRE 运行应用
FROM eclipse-temurin:17-jre

VOLUME /tmp
WORKDIR /app

# 创建必要的目录
RUN mkdir -p /app/data /app/data/uploads

# 从构建阶段复制编译好的 jar 文件
COPY --from=build /build/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && \
    echo $TZ > /etc/timezone

# 启动应用
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/app/app.jar"]
