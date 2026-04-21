# 图书管理系统（Vue3 + SpringBoot，无数据库）

一个小体量前后端分离项目：

- 前端：Vue3 + Vite
- 后端：Spring Boot 3
- 存储：内存集合（不使用数据库）

## 目录

- `backend-springboot`：后端服务（默认 `8080`）
- `frontend-vue3`：前端项目（默认 `5173`）

## 启动步骤

### 1. 启动后端

```bash
cd backend-springboot
mvn spring-boot:run
```

后端接口：

- `GET /api/books` 查询图书
- `POST /api/books` 新增图书
- `PUT /api/books/{id}` 更新图书
- `DELETE /api/books/{id}` 删除图书

### 2. 启动前端

```bash
cd frontend-vue3
npm install
npm run dev
```

浏览器打开：`http://localhost:5173`

## 说明

- 项目无数据库，重启后端后会恢复为初始化的示例图书。
- 如需接入数据库，可在 `BookService` 基础上替换为 JPA/MyBatis 实现。
