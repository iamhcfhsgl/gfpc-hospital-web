# 广药职附属医院官网 Demo

> GYZY Affiliated Hospital · 医院官网 + 内容管理后台（Spring Boot + MyBatis-Plus + LayUI）

基于 Spring Boot 与 LayUI 搭建的医院官网演示项目，采用「前台展示 + 后台管理」的双端结构：前台所有栏目内容来自数据库，后台可对栏目、留言、账号进行增删改查。本项目为广东食品药品职业学院软件技术专业《JAVA Web 应用开发》课程实训作品，仅用于教学演示，**非真实医院官网，页面中的备案号、电话、科室与医师信息均为示例数据**。

## 功能特性

### 前台（`/index.html`）

- 顶栏品牌区、随时间段变化的问候语（早上好 / 上午好 / 中午好 / 下午好 / 晚上好）、留言建议与后台管理入口
- 医院服务导航：栏目列表由 `/classList/listAll` 动态渲染，点击切换右侧内容（iframe 承载，正文支持换行）
- 面包屑：`首页 / 当前栏目`，「首页」可点击回到第一个栏目，右侧显示实时日期
- 留言建议：匿名提交（昵称可留空，默认「匿名网友」），提交前需通过本地图形验证码，提交后不可修改或删除，由后台审核处理
- 页脚：网站地图（按数据库栏目动态生成）、隐私政策、GitHub 仓库入口、ICP 备案与公安备案链接
- 响应式：≤900px 切换为手机布局，导航横向滑动，内容区整宽

### 后台（访问 `/admin`）

- 登录守卫：未登录访问自动跳转 `login.html`，登录需账号、密码与图形验证码，支持 `?switch=1` 切换账号
- 右上角账号下拉：账号设置 / 切换账号 / 退出登录
- 菜单栏可折叠：桌面折叠后内容区满宽并记忆状态，手机端为抽屉式（右上角关闭 + 遮罩）
- 数据概览：栏目总数、留言总数、后台账号数（仅 `ADMIN`）、接口状态、刷新时间、当前端口、当前协议（HTTP / HTTPS），卡片可点击跳转，停留时每 10 秒自动刷新
- 内容管理：栏目管理（增删改查 + 搜索 + 批量多选删除）、留言管理（查看 / 编辑 / 删除 + 搜索 + 批量多选删除）
- 用户管理：账号列表（仅 `ADMIN`，可分页、可修改他人账号、批量删除）、新增账号、重置密码、删除账号，管理员账号带 ADMIN 特权标识
- 角色分权：`ADMIN` 全功能；`STAFF` 无「账号列表」，只能改自己的账号与密码，内容管理不受限（后端接口同步校验）
- 列表批量操作：表格每行行首是勾选框，表头复选框或工具栏「全选」可一键全选，工具栏右侧实时显示已选数量，删除前二次确认
- 关于系统：构建时间、启动时间、运行环境、技术栈与开源致谢、本站地址（点击复制）与公网演示地址

## 更新日志

每次迭代对应一个版本号，从 `0.1.0` 开始，一个提交一个版本；文件按版本命名，放在 [`changelog/`](changelog/README.md) 目录。后台「关于系统」页会直接读取这些文件，显示当前版本并可点击查看历史日志，GitHub 与后台读的是同一份内容。

## 技术栈

| 分类 | 选型 |
| --- | --- |
| 语言 / 运行时 | Java 21 |
| 后端框架 | Spring Boot 4.2.0、Spring MVC、内嵌 Tomcat |
| 持久层 | MyBatis-Plus 3.5.19（`mybatis-plus-spring-boot4-starter`）、HikariCP |
| 数据库 | MySQL 8.4（`utf8mb4`） |
| 前端 | LayUI 2.9.21、原生 HTML / CSS / JavaScript |
| 构建 | Maven 3.9、`spring-boot-maven-plugin`（含 `build-info`） |
| 会话 | HttpSession（`ADMIN_USER`），角色区分 `ADMIN` / `STAFF` |

## 项目结构

```
demo
├── pom.xml
├── README.md
├── changelog/                            版本更新日志（按版本分文件）
└── src/main
    ├── java/com/example/demo
    │   ├── DemoApplication.java          启动类（@MapperScan 三个 mapper 包）
    │   ├── classlist/                    栏目模块：entity / mapper / service / controller
    │   ├── message/                      留言模块：entity / mapper / service / controller
    │   ├── admin/                        后台账号模块（登录、账号管理）
    │   └── about/                        构建信息接口
    └── resources
        ├── application.yml               端口、数据源配置
        └── static
            ├── index.html                前台首页（单页 + iframe 内容区）
            ├── images/logo.png           站点 Logo（校徽）
            ├── images/hero.jpg           首屏大图
            └── admin
                ├── index.html            后台主页（LayUI 经典后台布局，访问入口 /admin）
                └── login.html            登录页（账号密码 + 图形验证码）
```

## 数据库

库名 `hosi`，共三张表：

```sql
CREATE TABLE class_list (
  id INT PRIMARY KEY AUTO_INCREMENT,
  class_name VARCHAR(50) NOT NULL COMMENT '栏目名称',
  memo TEXT COMMENT '栏目正文'
) COMMENT '栏目表';

CREATE TABLE message (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nickname VARCHAR(50) DEFAULT '匿名网友' COMMENT '昵称',
  content VARCHAR(1000) NOT NULL COMMENT '留言内容',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间'
) COMMENT '留言表';

CREATE TABLE admin_user (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL COMMENT '登录账号',
  password VARCHAR(100) NOT NULL COMMENT '登录密码',
  role VARCHAR(20) DEFAULT 'STAFF' COMMENT 'ADMIN / STAFF'
) COMMENT '后台账号表';
```

初始化账号：`admin / 123456`（角色 `ADMIN`，拥有全部权限；登录后可在「账号设置」中修改密码，也可在「账号列表」中新增账号）；演示用普通管理员 `doctor1 / 123456`（角色 `STAFF`，无账号列表权限）。

## 接口一览

| 模块 | 接口 | 说明 |
| --- | --- | --- |
| 验证码 | `GET /captcha` | 生成四位图形验证码（PNG），验证码存于会话，校验即失效 |
| 栏目 | `GET /classList/listAll` | 查询全部栏目（返回 `id / class_name / memo`） |
| 栏目 | `POST /classList/add·update·delete` | 新增 / 修改 / 删除栏目（字段 `className`、`memo`、`id`） |
| 栏目 | `POST /classList/deleteBatch` | 批量删除栏目（`ids` 数组） |
| 留言 | `POST /message/add` | 匿名提交留言（公开，需带 `code` 验证码） |
| 留言 | `GET /message/listAll` | 查询留言列表 |
| 留言 | `POST /message/update·delete` | 编辑 / 删除留言（后台） |
| 留言 | `POST /message/deleteBatch` | 批量删除留言（`ids` 数组） |
| 账号 | `POST /admin/login·logout` | 登录（需带 `code` 验证码）/ 退出 |
| 账号 | `GET /admin/current` | 当前登录信息（未登录返回 `success: false`） |
| 账号 | `POST /admin/updateAccount` | 修改自己的账号与密码（任意角色） |
| 账号 | `GET /admin/users` | 账号列表（仅 `ADMIN`） |
| 账号 | `POST /admin/addUser·resetPassword·deleteUser` | 新增 / 重置密码 / 删除账号（仅 `ADMIN`） |
| 账号 | `POST /admin/updateUser·deleteUsers` | 修改指定账号 / 批量删除账号（仅 `ADMIN`） |
| 账号 | `GET /admin/stats` | 概览统计（`ADMIN` 额外返回后台账号数） |
| 关于 | `GET /about/info` | 构建时间、启动时间、JDK 与操作系统版本、当前站点版本 |
| 关于 | `GET /about/changelog` | 站点版本列表与指定版本的更新日志（`version` 参数可省略） |

## 本地运行

1. 准备 MySQL 8（默认库名 `hosi`），按上面的 SQL 建表并插入初始账号；
2. 修改 `src/main/resources/application.yml` 中的数据源账号密码；
3. 启动项目：

   ```bash
   mvn spring-boot:run
   ```

   或打包后运行：

   ```bash
   mvn -DskipTests package
   java -jar target/demo-0.0.1-SNAPSHOT.jar
   ```

4. 访问地址：
   - 前台：<http://localhost:8080/index.html>
   - 后台登录：<http://localhost:8080/admin/login.html>
   - 后台主页：<http://localhost:8080/admin>

## 开源致谢

- [Spring Boot](https://spring.io/projects/spring-boot) — Apache License 2.0，应用框架与自动装配
- [MyBatis-Plus](https://baomidou.com/) — Apache License 2.0，通用 Mapper 与 CRUD 封装
- [LayUI](https://layui.dev/) — MIT License，后台管理界面组件库
- [MySQL](https://www.mysql.com/) — GPL v2，关系型数据库
- [HikariCP](https://github.com/brettwooldridge/HikariCP) — Apache License 2.0，数据库连接池

站点 Logo 使用广东食品药品职业学院校徽（本校素材），院区大图取自公开网络图库，仅用于教学演示。

## 声明

本项目为课程实训作业，页面文案、备案号（粤ICP备 00000000 号 / 粤公网安备 00000000000000 号）、联系电话与医师信息均为示例，不构成任何真实医疗服务承诺。
