# ASMR 助眠综合平台

融合哔哩哔哩（B站）交互设计与 ASMR 垂直领域特色的视频内容平台。

## 技术栈

### 前端
- Vue.js 3 + Vite + TypeScript
- Element Plus 组件库
- Pinia 状态管理
- Vue Router 4
- Axios HTTP 客户端
- SCSS 样式预处理
- Canvas 弹幕渲染引擎

### 后端
- Spring Boot 2.7 + Java 17
- MyBatis Plus 3.5
- MySQL 8.0 主数据库
- Redis 7 缓存
- Elasticsearch 8 搜索
- RabbitMQ 消息队列
- Netty WebSocket 实时弹幕
- JWT 双 Token 认证
- Knife4j API 文档

### 基础设施
- Docker + Docker Compose
- Nginx 反向代理
- Kubernetes 部署（规划中）

## 项目结构

```
asmr-platform/
├── asmr-web/          # 前端 Vue 3 项目
├── asmr-api/          # 后端 Spring Boot 项目
├── docker-compose.yml # 本地中间件一键启动
├── nginx/             # Nginx 配置
└── sql/               # 数据库初始化脚本
```

## 快速开始

### 1. 启动本地中间件

```bash
docker-compose up -d
```

启动 MySQL、Redis、Elasticsearch、RabbitMQ。

### 2. 启动后端

```bash
cd asmr-api
mvn spring-boot:run
```

后端运行在 `http://localhost:8080`，API 文档位于 `http://localhost:8080/doc.html`。

### 3. 启动前端

```bash
cd asmr-web
npm install
npm run dev
```

前端运行在 `http://localhost:5173`。

## 核心功能

- 视频播放（HLS 自适应码率）
- 实时弹幕系统（WebSocket + Canvas 渲染）
- 用户认证（JWT 双 Token + 第三方登录）
- 视频投稿（分片上传 + FFmpeg 转码）
- 协同过滤推荐算法
- Elasticsearch 全文搜索
- 互动系统（点赞 / 投币 / 收藏 / 评论）
- 后台管理（审核 / 统计 / 配置）

## ASMR 内容分区

| 分区 | 说明 |
|------|------|
| 自然声 | 雨声、海浪、森林白噪音 |
| 触发音 | 敲击、摩擦、刷子声 |
| 角色扮演 | 情景模拟、角色互动 |
| 冥想 | 引导冥想、呼吸练习 |
| 耳语 | 轻声耳语、ASMR 朗读 |
| 敲击声 | 键盘、指尖敲击 |

## 开发团队

XXX 技术团队

## License

MIT
