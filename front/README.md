# Vue 前端项目

这是一个使用 Vue 3 + Vite + md-editor-v3 构建的前端聊天界面，支持 Markdown 编辑和渲染。

## 功能特性

- ✅ **Markdown 编辑器**：使用 md-editor-v3 作为输入框，支持丰富的 Markdown 语法
- ✅ **Markdown 渲染**：消息内容支持 Markdown 格式显示
- ✅ **流式响应**：实时显示 AI 回答内容
- ✅ **打字动画**：流式响应时的打字指示器
- ✅ **响应式设计**：适配不同屏幕尺寸

## 开发模式

1. 安装依赖（如果还没有安装）：
```bash
cd front
npm install
```

2. 启动开发服务器：
```bash
npm run dev
```

开发服务器会在 `http://localhost:5173` 启动，并自动代理 `/api` 请求到 Spring Boot 后端（`http://localhost:8080`）。

## 构建生产版本

构建后的文件会自动输出到 Spring Boot 的 `src/main/resources/static` 目录：

```bash
npm run build
```

构建完成后，启动 Spring Boot 应用，访问 `http://localhost:8080` 即可看到 Vue 构建的前端页面。

## 项目结构

- `src/components/Chat.vue` - 聊天组件（集成 md-editor-v3）
- `src/App.vue` - 主应用组件
- `src/main.js` - 入口文件
- `vite.config.js` - Vite 配置文件（包含代理和构建配置）

## 使用的技术栈

- **Vue 3** - 前端框架
- **Vite** - 构建工具
- **md-editor-v3** - Markdown 编辑器组件
  - 支持 Markdown 编辑
  - 支持 Markdown 预览渲染
  - 丰富的工具栏功能

## Markdown 编辑器功能

md-editor-v3 提供了以下功能：

- **文本格式化**：粗体、斜体、下划线、删除线
- **标题**：支持 H1-H6 标题
- **列表**：有序列表、无序列表
- **代码**：行内代码、代码块
- **链接和表格**：支持插入链接和表格
- **撤销/重做**：支持操作历史
- **全屏编辑**：支持全屏模式
- **目录**：自动生成目录

## 注意事项

- 开发时：使用 `npm run dev`，Vite 会启动开发服务器并代理 API 请求
- 生产时：使用 `npm run build`，构建文件会输出到 Spring Boot 的 static 目录
- 确保 Spring Boot 后端在 `http://localhost:8080` 运行
- md-editor-v3 的样式已自动导入，无需额外配置