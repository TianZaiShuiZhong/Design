# 技术文档

## 架构概览
- 前端：Vue 3 + Vite + Element Plus，使用 axios 请求 `/api`，Vite 代理到后端。全局样式在 `frontend/src/assets/main.css`，主题变量支持明/暗模式。
- 后端：Spring Boot 3，JPA + MySQL，开放 REST API。上传图片存储到本地磁盘 `backend/uploads/images` 并通过接口回显。
- 部署：前后端分离，前端可静态托管；后端独立运行并暴露 `/api/*`。

## 关键功能与实现
### 1) 登录与头像
- 登录接口：`POST /api/auth/login`，成功后 `store.login` 写入 `localStorage`。
- 头像展示：`frontend/src/components/Layout.vue` 使用缓存头像（未登录也显示），支持本地图片上传；上传调用 `POST /api/upload/image` 返回的 `url`。
- 后端更新头像：`PUT /api/users/{id}`。

### 2) 博客
- 列表/详情：`GET /api/blog`、`GET /api/blog/{id}`。
- 创建/编辑/删除：`POST /api/blog`、`PUT /api/blog/{id}`、`DELETE /api/blog/{id}`，管理员权限在前端校验。
- 视图文件：`frontend/src/views/BlogView.vue`、`frontend/src/views/BlogPostView.vue`。
- 封面上传：发布/编辑对话框支持本地选择，调用 `/api/upload/image`，返回 URL 填入封面。
- Markdown 渲染：`marked` 在文章详情页渲染内容。

### 3) 摄影集
- 接口：`GET /api/photos`、`POST /api/photos`、`DELETE /api/photos/{id}`。
- 视图：`frontend/src/views/PhotographyView.vue`，支持本地上传图片到 `/api/upload/image`，自动填充 URL。
- 通过路由参数 `photoId` 可直接打开指定图片（用于搜索跳转）。

### 4) 工具箱
- 文件分享：`POST /api/toolbox/upload` 上传文件，返回 6 位提取码与下载链接；`GET /api/toolbox/info/{code}` 查询；`GET /api/toolbox/download/{code}` 下载并计数。
- 文档转换（前端）：Markdown/纯文本导出 PDF/TXT，使用 `jsPDF` 与 `marked`，无后端依赖。
- 搜索：右上角搜索框回车，前端拉取文章与摄影并按标题过滤，结果弹窗点击跳转。

### 5) 图片上传接口
- Controller：`backend/src/main/java/com/example/blog/controller/UploadController.java`
- 路由：
  - `POST /api/upload/image`：表单字段 `file`，保存到 `uploads/images`，返回 `{ url, filename }`。
  - `GET /api/upload/image/{filename}`：内联返回图片，供前端直接引用。

## 运行与配置
- 数据库：`application.properties` 中配置 MySQL 连接，默认 `blog_db`，`root/123456`。
- 启动后端：`java -cp "target/classes;target/BOOT-INF/lib/*" com.example.blog.BlogApplication`（或 IDE 运行 `BlogApplication`）。
- 启动前端：`npm run dev -- --host`（默认 5173），Vite 代理 `/api` 到 `http://localhost:8080`。
- 静态资源：背景图位于 `frontend/public/backgrounds/wallpaper.jpg`，替换同名文件即可。

## 目录索引（常用）
- 前端：`frontend/src/components/Layout.vue`（布局/搜索/主题），`frontend/src/views/*.vue`（各页面），`frontend/src/assets/main.css`（主题与全局样式）。
- 后端：`backend/src/main/java/com/example/blog/controller/*.java`（接口），`backend/src/main/java/com/example/blog/service/*.java`，实体与仓库位于对应 package。
- 上传文件夹：`backend/uploads/images`（图片），`backend/uploads`（工具箱文件）。

## 后续可扩展
- 添加后端鉴权拦截器，统一校验管理员权限。
- 上传文件存云存储（对象存储）并返回可访问 URL。
- 工具箱文档转换可接入后端服务或第三方 API（目前为前端导出）。
- 搜索可改为后端分页搜索以减少前端数据量。
