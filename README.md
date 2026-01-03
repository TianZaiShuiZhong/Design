# 个人博客项目

前后端分离的个人博客，包含博客、摄影集、工具箱、主题切换和本地图片上传等功能。
**项目结构**
```
c:\blog
├─backend
│  ├─src
│  │  ├─main
│  │  │  ├─java/com/example/blog
│  │  │  │  ├─controller   # Blog/Photo/Toolbox/Upload/Auth 等接口
│  │  │  │  ├─service      # 业务逻辑、校验、计数
│  │  │  │  ├─repository   # JPA 仓库接口
│  │  │  │  └─entity       # 数据表实体
│  │  │  └─resources       # application.properties 等配置
│  ├─target                # 已打包产物与依赖
│  └─uploads               # 文件与图片存储（images、文件分享）
├─frontend
│  ├─public
│  │  └─backgrounds        # 背景图（wallpaper.jpg）
│  ├─src
│  │  ├─assets             # 全局样式等
│  │  ├─components         # Layout 等复用组件
│  │  ├─views              # Blog/Photography/Toolbox 等页面
│  │  ├─router             # 路由配置
│  │  ├─utils              # request.js 等工具
│  │  └─store.js           # 全局用户状态
│  ├─package.json
│  └─vite.config.js
├─docs                     # 技术文档、论文等
└─页面整体设计.md / README.md 等
```
管理员：用户名 `admin`，初始密码 `123456`
当前仓库下的启动命令（PowerShell）：

后端：
cd c:\blog\backend
java -cp "target/classes;target/BOOT-INF/lib/*" com.example.blog.BlogApplication
前端（开发模式）：
cd c:\blog\frontend
npm run dev -- --host    # 默认端口 5173
确保 Java 17、MySQL 已就绪。

## 功能概览
- 博客：文章列表、详情、发布/编辑/删除（管理员），Markdown 渲染，封面上传。
- 摄影集：图片墙、查看大图、删除（管理员），本地图片上传。
- 工具箱：文件分享（生成提取码、下载）、文档转换（Markdown/纯文本导出 PDF/TXT），搜索入口。
- 账号：管理员登录、头像可本地上传，未登录也能显示缓存头像。
- 主题与背景：明/暗模式切换，背景图位于 `frontend/public/backgrounds/wallpaper.jpg`。
- 全局搜索：右上角搜索文章标题与摄影标题。

## 快速开始

### 前端（Vite + Vue3）
```bash
cd frontend
npm install
npm run dev -- --host  # 默认 5173
```

### 后端（Spring Boot 3）
准备环境：Java 17+，MySQL 已运行并有 `blog_db` 库。

如需修改数据库账号，编辑 `backend/src/main/resources/application.properties`。

启动方式（当前仓库已有打包产物）：
```bash
cd backend
# 使用 classpath 方式运行，确保包含依赖
java -cp "target/classes;target/BOOT-INF/lib/*" com.example.blog.BlogApplication
```

上传生成的图片存放在 `backend/uploads/images`，文件分享的临时文件在 `backend/uploads`。

## 主要接口
- 认证：`POST /api/auth/login`
- 文章：`GET /api/blog`、`GET /api/blog/{id}`、`POST /api/blog`、`PUT /api/blog/{id}`、`DELETE /api/blog/{id}`
- 摄影：`GET /api/photos`、`POST /api/photos`、`DELETE /api/photos/{id}`
- 文件分享：`POST /api/toolbox/upload`、`GET /api/toolbox/download/{code}`、`GET /api/toolbox/info/{code}`
- 图片上传：`POST /api/upload/image`（multipart，字段名 `file`，返回 `url` 可直接用于头像/封面/摄影）

## 常用路径
- 前端入口：`frontend/src/main.js`
- 布局与顶栏：`frontend/src/components/Layout.vue`
- 博客视图：`frontend/src/views/BlogView.vue`、`frontend/src/views/BlogPostView.vue`
- 摄影集视图：`frontend/src/views/PhotographyView.vue`
- 工具箱视图：`frontend/src/views/ToolboxView.vue`
- 后端上传接口：`backend/src/main/java/com/example/blog/controller/UploadController.java`

## 其他
- 背景图替换：将图片放入 `frontend/public/backgrounds/` 并重命名 `wallpaper.jpg`。
- 明暗模式：右上角月亮/太阳按钮切换，偏好保存在 `localStorage`。
- 搜索：右上角搜索框回车，弹窗展示匹配的文章/摄影结果。

