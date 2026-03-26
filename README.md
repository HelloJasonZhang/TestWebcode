# 霁风城市噪声与静音共治平台

> 面向居民、商户、物业与城管协同处理噪声问题的一体化管理平台

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)

---

## 🚀 快速开始

### Docker 部署（推荐）

```bash
# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

访问: http://localhost:8080

### 本地运行

```bash
# 编译
mvn clean package -DskipTests

# 运行
java -jar target/noise-platform-0.0.1-SNAPSHOT.jar
```

---

## 👥 测试账户

| 角色      | 邮箱                | 密码        |
| --------- | ------------------- | ----------- |
| 管理员    | admin@jifeng.com    | admin123    |
| 执法人员  | law@jifeng.com      | law123      |
| 物业人员  | property@jifeng.com | property123 |
| 居民/商户 | resident@jifeng.com | user123     |

---

## ✨ 功能特性

### 用户管理
- ✅ 邮箱密码登录 / 邮箱验证码登录
- ✅ 登录失败3次锁定15分钟
- ✅ 用户注册（默认居民/商户角色）
- ✅ 管理员可手动解锁用户

### 噪声举报
- ✅ 地图选点 + 门牌号定位
- ✅ 噪声类型：施工/餐饮/广场舞/宠物/交通/其他
- ✅ 上传音频/视频/照片
- ✅ 自动生成分贝曲线（可手动补录）
- ✅ 邻居匿名联署与补充证据
- ✅ 同址同类24小时内自动合并

### 事件处理
- ✅ 完整流程：受理 → 派单 → 到场 → 整改 → 复核 → 结案
- ✅ 智能派单（物业/执法人员）
- ✅ 处置记录、整改要求、复核时间
- ✅ 超时自动升级并通知上级
- ✅ 升级后仍可继续处理

### 权限管理
- ✅ 基于角色的权限控制（RBAC）
- ✅ 标签页访问权限（11个页面权限）
- ✅ 操作权限（处理事件、关闭事件）
- ✅ 动态权限配置

### 系统管理
- ✅ 用户管理（创建、编辑、删除、解锁）
- ✅ 黑名单管理（邮箱/手机号）
- ✅ 角色权限配置
- ✅ 系统配置（噪声阈值、处理时限）
- ✅ 网格管理
- ✅ 操作审计日志
- ✅ 数据导出（Excel）

---

## 🛠 技术栈

- **后端**: Spring Boot 3.x + Java 17
- **数据库**: H2 Database (嵌入式)
- **安全**: Spring Security
- **前端**: Thymeleaf + Tailwind CSS
- **容器**: Docker + Docker Compose

---

## 📦 Docker 命令

```bash
# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 查看状态
docker-compose ps

# 重启服务
docker-compose restart

# 停止服务
docker-compose down

# 重新构建
docker-compose up -d --build

# 进入容器
docker exec -it jifeng-noise-platform sh
```

---

## ❓ 常见问题

### 1. Docker 构建失败

**问题**: 无法连接到 Docker Hub

**解决**: 配置 Docker 镜像加速器

在 Docker Desktop 设置中添加：
```json
{
  "registry-mirrors": [
    "https://docker.mirrors.ustc.edu.cn",
    "https://hub-mirror.c.163.com"
  ]
}
```

### 2. 邮件验证码发送失败

**解决**: 验证码会显示在控制台，查看日志获取：
```bash
docker-compose logs -f | findstr "验证码"
```

### 3. 端口被占用

**解决**: 修改 `docker-compose.yml` 中的端口：
```yaml
ports:
  - "8081:8080"  # 改为其他端口
```

### 4. 数据丢失

**解决**: 数据存储在 `./data` 目录，定期备份：
```bash
tar -czf backup-$(date +%Y%m%d).tar.gz data/
```

---

## 📝 更新日志

### v1.0.0 (2026-03-05)

- ✅ 用户注册登录（邮箱密码/验证码）
- ✅ 登录失败3次锁定15分钟
- ✅ 噪声事件举报与处理
- ✅ 完整的事件处理流程
- ✅ 基于角色的权限管理
- ✅ 统计看板与数据分析
- ✅ 系统管理功能
- ✅ Docker 容器化部署

---

**霁风城市噪声平台** - 共建宁静宜居城市 🏙️
