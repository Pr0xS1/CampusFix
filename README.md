# 校修通 CampusFix

校园报修管理系统的后端。学生线上提交报修单，管理员按工种派单，维修工接单上门、完工上传照片，报修人评价——每一步都留痕可查。

分层结构参考黑马程序员 Tlias 教学项目，数据模型和接口按「校园报修」重新设计，没有使用课程原代码。当前进度：**44 个接口完成 30 个**，核心 CRUD 全部可跑，状态流转和统计还没做。

## 快速了解

- 三个角色：`1` 管理员、`2` 维修工、`3` 报修人，权限判断在后端做
- 报修单有 6 个状态：`0` 待派单 → `1` 已派单 → `2` 维修中 → `3` 已完成 → `5` 已评价，中途可 `4` 取消
- 所有接口返回 `{ code, msg, data }`，`code` 为 `1` 成功、`0` 失败
- 登录后拿 JWT，之后每个请求带 `Authorization: Bearer <token>`

## 技术栈

| 层 | 选型 |
|---|---|
| 语言 / 框架 | Java 17 · Spring Boot 4.0.9 |
| 持久层 | MyBatis 4.0.1（XML 写 SQL）+ MySQL 8 |
| 分页 | PageHelper 4.1.1 |
| 登录 | JWT（jjwt 0.13.0）+ Spring 拦截器 |
| 其他 | Lombok、Logback |

## 已完成 / 待完成

| 模块 | 接口数 | 状态 | 说明 |
|---|---|:--:|---|
| 认证 | 3 | ✅ | 登录、登出、当前用户 |
| 文件上传 | 1 | ✅ | 本地磁盘存储，按业务 + 日期分目录 |
| 班组 | 5 | ✅ | 增删改查 + 下拉 |
| 维修工 | 8 | ✅ | 分页、详情、增删改、改密码、派单候选 |
| 楼宇 | 6 | ✅ | 增删改查 + 下拉 |
| 报修单 | 7 / 13 | 🟡 | 列表、详情、提交、重复检测、修改、删除、流转记录 |
| 状态流转 | 0 / 6 | ⬜ | 派单、接单、开始维修、完工、取消、评价 |
| 统计 | 0 / 7 | ⬜ | 工作台、趋势、类型/楼宇分布、排行、时长、评价 |
| 操作日志 | 0 / 1 | ⬜ | 需要引入 AOP |

## 快速开始

### 1. 环境

JDK 17+、MySQL 8、Maven 3.9+（仓库自带 `mvnw`，不装 Maven 也能跑）。

### 2. 建库

按文件名顺序执行 `sql/` 下的脚本：

```
01_dept.sql  →  02_building.sql  →  03_emp.sql
→  05_repair_order.sql  →  06_repair_flow.sql  →  07_emp_log.sql
```

脚本自带 `CREATE DATABASE IF NOT EXISTS CampusFix`，可以单独执行。

> ⚠️ 每个脚本开头都有 `DROP TABLE IF EXISTS`，**是重建而不是增量更新**。库里有数据时别直接跑，先备份。

### 3. 配置

```bash
cp src/main/resources/application.yml.example src/main/resources/application.yml
```

把里面的 `YOUR_HOST` / `YOUR_USERNAME` / `YOUR_PASSWORD` 换成自己的，JWT 密钥换成 32 位以上的随机串（`openssl rand -base64 48`）。

真实的 `application.yml` 在 `.gitignore` 里，不会被提交。

### 4. 启动

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

默认端口 `8080`。

### 5. 验证

```bash
# 登录，换成库里已有的账号
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"<用户名>","password":"<密码>"}'

# 用返回的 token 查列表
curl http://localhost:8080/emps?page=1&pageSize=10 \
  -H "Authorization: Bearer <token>"
```

## 接口约定

**统一响应**

```json
{ "code": 1, "msg": "success", "data": {} }
```

`msg` 在失败时是可以直接展示给用户的文案，比如「楼宇名称「实验楼」已存在」。业务代码里 `throw new BusinessException("...")`，由全局异常处理器转成 `code: 0`，Controller 不写 try-catch。

**分页**

`{ "total": 7, "rows": [...] }`，页码从 1 开始。

**认证**

| 场景 | `msg` | 前端处理 |
|---|---|---|
| 没带 token | 未登录，请先登录 | 跳登录页 |
| token 过期 | 登录已过期，请重新登录 | 清 token 跳登录页 |
| 签名错 / 被篡改 | 登录凭证无效，请重新登录 | 清 token 跳登录页 |

白名单只有三个：`POST /auth/login`、`/upload/**`（图片由 `<img>` 直接加载，不带请求头）、`/error`。

**上传**

`POST /files/upload`，`multipart/form-data`，字段 `file`，可选 `bizType`（`avatar` / `order` / `finish`）。返回 `{ url, originalName, size }`，`url` 形如 `/upload/order/2026/12/04/xxx.png`。单文件 5MB，支持 jpg / jpeg / png / webp。

## 目录结构

```
CampusFix
├── sql/                              建表脚本，按序号执行
├── src/main/java/com/pr0xs1/campusfix
│   ├── controller/                   接口层：收参、调 Service、包 Result
│   ├── service/ + service/impl/      业务层：校验、权限、事务
│   ├── mapper/                       MyBatis 接口，SQL 在同名 XML 里
│   ├── pojo/                         实体、查询参数、VO
│   ├── config/                       拦截器注册、静态资源映射、Jackson 配置
│   ├── interceptor/                  JWT 登录拦截器
│   ├── exception/                    BusinessException + 全局异常处理
│   ├── handler/                      自定义 TypeHandler
│   └── util/                         JWT、MD5
└── src/main/resources
    ├── application.yml               本地配置（已 gitignore）
    ├── application.yml.example       模板，入库
    ├── logback.xml
    └── mapper/*.xml                  动态 SQL
```

## 几个设计上的选择

这些是「教程里一句带过、实际写起来必须处理」的地方，代码注释里都有对应说明：

1. **登录不区分「账号不存在」和「密码错误」**  
   统一返回「用户名或密码错误」。分开提示等于告诉别人哪些账号真实存在。停用账号的判断放在密码校验**之后**，否则随便填个密码就能探出账号是否被停用。

2. **JWT 是无状态的，服务端没法让旧 token 立刻失效**  
   所以 `GET /auth/me` 每次都查一次数据库看账号状态：管理员停用某人后，对方刷新页面就会被拦下。`/auth/logout` 只是给前端一个明确信号，真正生效靠前端删 token。

3. **拦截器默认全拦，白名单用排除法**  
   只拦业务接口的话，以后新增接口忘了登记就是裸奔；全拦之后忘了登记最多多一次 401。拦截器里直接抛异常交给全局处理器，不手写 `response.getWriter()` 拼 JSON。

4. **数据权限在 Service 层判断**  
   管理员看全部，维修工只看派给自己的，报修人只看自己提交的。前端藏按钮只是 UI，接口是公开的，改个 id 就能越权。

5. **改状态一律用条件更新**  
   `UPDATE ... WHERE id = ? AND status = ?`，影响行数为 0 就说明被别人抢先改了。不能「先查状态、再改」，两个管理员同时派单会都成功。

6. **逻辑删除只用在报修单上**  
   报修记录是审计凭证，不能物理删；班组、楼宇这些基础数据删除前检查引用即可。查重（用户名、楼宇名）要排除已删除的记录，否则删掉的用户名永远不能再用。

## 开发约定

- **分层**：Controller 只收参和包结果，校验与异常抛在 Service，SQL 只在 Mapper/XML
- **分支**：一个模块一个 `feature/xxx` 分支，完成后 `--no-ff` 合并回 `master`，保留合并节点
- **提交信息**：`type(scope): 摘要`，如 `feat(order): 完成报修单提交与重复检测`
- **敏感配置**：密码、密钥只写在本地 `application.yml`，仓库里只有模板

## 待办

- [ ] 状态流转 6 个接口（派单 / 接单 / 开工 / 完工 / 取消 / 评价），重点在事务与并发
- [ ] 统计 7 个接口（纯聚合 SQL）
- [ ] 操作日志（引入 `spring-boot-starter-aop`）
- [ ] 前端页面
- [ ] 部署（Nginx 托管静态资源 + 反向代理）

## 说明

个人练手项目。业务背景和分层思路参考黑马程序员 Tlias 课程，表结构、接口定义和业务规则按校园报修场景重新设计。
