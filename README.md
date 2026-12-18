# 广药职附属医院官网 Demo

**简体中文** · [English](README.en.md)

> GYZY Affiliated Hospital · 医院官网 + 内容管理后台（Spring Boot + MyBatis-Plus + LayUI）

基于 Spring Boot 与 LayUI 搭建的医院官网演示项目，采用「前台展示 + 后台管理」的双端结构：前台所有栏目内容来自数据库，后台可对栏目、留言、账号进行增删改查。本项目为广东食品药品职业学院软件技术专业《JAVA Web 应用开发》课程实训作品，仅用于教学演示，**非真实医院官网，页面中的备案号、电话、科室与医师信息均为示例数据**。

- 源码仓库：<https://github.com/iamhcfhsgl/gfpc-hospital-web>

## 界面预览

> 截图只做整体风格展示，不随每个版本重拍；具体交互以实际页面为准。

前台首页：顶栏品牌区 + 首屏主视觉 + 左侧服务导航 + 右侧内容区。

![前台首页](docs/images/home.png)

后台登录：账号密码 + 图形验证码，页面底部给出演示账号。

![后台登录](docs/images/admin-login.png)

数据概览：统计卡片可点击跳转，停留时每 10 秒自动刷新（只刷新数字与栏目预览，保留展开状态）。

![数据概览](docs/images/admin-dashboard.png)

栏目管理：行首勾选框支持多选批量删除，工具栏右侧实时显示已选数量。

![栏目管理](docs/images/admin-content.png)

## 功能特性

### 前台（`/index.html`）

- 顶栏吸顶：位于顶部时纯白、无分割线，向下滚动后自动变成半透明磨砂玻璃并带轻微投影，回到顶部恢复
- 站点标识可配置：顶栏品牌名称 / 英文名、浏览器标题、页脚版权、客服头像与标签页图标都读后台「站点信息」里的名称与 Logo，未配置时使用默认院名与院徽
- 首屏主视觉：默认三张同风格院区大图轮播（6 秒切换、左侧圆点可点、鼠标悬停暂停），图片可在后台替换、增减与拖动排序
- 顶栏品牌区、随门诊时间变化的状态提示（门诊开放中 / 门诊时间与急诊）、在线客服与留言建议入口；后台没有前台入口，需要手动访问 `/admin`
- 医院服务导航：固定栏目（医院介绍 / 科室导航 / 联系我们 / 健康资讯 / 留言建议）写死入口，自定义栏目由 `/classList/listAll` 动态渲染；整体顺序由后台「导航排序」配置，也存在数据库里
- 固定页面：医院介绍、联系我们正文走 `/site/page`，后台可改文字但不能增删栏目
- 科室导航：读 `/department/list` 渲染两列科室卡片（名称、简介、细分标签），后台可增删改与排序
- 留言建议：匿名提交（昵称可留空，默认「匿名网友」），提交前需通过本地图形验证码；命中违规词直接拦截；提交成功后同一浏览器 1 分钟内不可再次提交
- 留言回复：每条留言下可直接回复，可选匿名或填写昵称；后台管理员的回复统一显示为「管理员」并有区分样式；游客昵称不允许冒用「管理员」，回复同样经过违规词校验与 20 秒提交间隔
- 留言列表：按日期分组展示，默认只加载最近 10 条，超出的通过「展开更多」分批加载，分组标题可折叠
- 公告展示：只保留首屏大图右侧的磨砂玻璃公告卡片（最新 3 条），点击卡片或底部入口弹出公告弹窗，列表与详情都在弹窗内完成；服务导航不再单列公告，顶栏也不再有整行公告条
- 智能客服：顶栏「在线客服」按钮（耳机图标），点击在按钮下方展开聊天面板（再点按钮、点页面其他位置或按 Esc 收起，鼠标划过不会自动弹出），自动推送欢迎语与 8 个快捷提问（门诊时间 / 预约挂号 / 医院地址 / 科室导航 / 医保报销 / 体检预约 / 停车指引 / 投诉建议）；问答全部在前端匹配，未命中统一回复兜底话术。纯演示组件，不接后端、不落库，刷新即清空，面板标题注明「智能应答，非真人坐席」
- 页脚：网站地图（按数据库栏目动态生成）、隐私政策、GitHub 仓库、学校官网入口、ICP 备案与公安网备链接
- 本站地址自动识别：内网 IP 显示「内网」标记，域名访问显示「公网」标记，协议按浏览器实际地址判断（反向代理到 HTTPS 也能正确显示）
- 响应式：窄屏自动切换为单列布局，导航横向滑动

### 后台（访问 `/admin`）

- 登录守卫：未登录访问自动跳转 `login.html`，登录需账号、密码与图形验证码；密码框右侧「眼睛」可切换明文显示；页面标注四个演示账号（`root` 超级管理员 / `admin` 普通管理员 / `editor` 科室维护 / `user01` 健康编辑，密码均为 `123456`）
- 右上角账号下拉：账号设置 / 退出登录
- 菜单栏可折叠：折叠后内容区满宽并记忆状态
- 数据概览：栏目总数、留言总数、后台账号数（仅 `ADMIN` 可见）、接口状态、刷新时间、当前端口、当前访问方式，卡片与「栏目总数 / 留言总数 / 账号数」均可点击跳转；栏目一览可逐条展开预览，停留时每 10 秒自动刷新且不打断已展开的预览
- 内容管理：站点信息（站点名称 / 英文名 / Logo 上传与恢复默认、首页轮播图管理、医院介绍与联系我们正文）、科室导航、自定义栏目（增删改查 + 搜索 + 批量删除）、健康资讯、公告管理
- 科室导航：增删改查 + 批量删除，操作列最右侧的「≡」按住上下拖动即可调整前台展示顺序，松手自动保存
- 导航排序：拖动「≡」调整前台左侧导航顺序，固定栏目与自定义栏目可任意穿插，顺序存 `site_config`
- 留言管理：整宽留言列表（含「回复」条数），点任意一行弹出详情，可看原文、游客回复，并以「管理员」身份直接回复或删除单条回复；不需要回复的留言不必点开
- 用户管理：账号列表把 `root`、`admin`、自定义角色账号全部列出（可分页、批量删除；当前登录账号禁止勾选删除）；超出自己管辖范围的账号（如普通管理员眼里的 `root` 与其它 `admin`）显示为「只读」，编辑 / 重置 / 删除按钮不出现；新增账号可选任意有权限的角色、重置密码（校验不能与旧密码重复）
- 角色管理：新增 / 改名 / 删除角色，按角色勾选可见的内容模块，卡片显示权限摘要与账号数；内置 `root` / `admin` 两个角色不可删除，`admin` 类角色只有超级管理员能改
- 三级分权：`root` 拥有全部功能并可管理所有账号与角色；`admin` 可维护账号与自定义角色、分配内容权限；自定义角色（健康编辑 / 公告发布 / 留言客服 / 科室维护）按分配给角色的内容模块显示菜单，看不到「用户管理」整组
- 权限只看角色：账号能做什么完全由所属角色决定，账号编辑弹窗里换角色即等于换权限——`root` 可把账号改成任意非 root 角色，`admin` 只能改自己管辖的账号、且只能选非管理类角色
- 权限分配：在「角色管理」里按内容管理菜单逐项勾选（站点信息、科室导航、自定义栏目、导航排序、健康资讯、公告管理、留言管理），归属该角色的账号只能看到并被允许修改勾选过的模块；菜单隐藏与接口拒绝双层校验。`root` 不受限制，`admin` 可给其他角色分配内容权限
- 密码安全：账号密码以 PBKDF2WithHmacSHA256 加盐散列存储（`pbkdf2$迭代$盐$摘要`），登录、改密、重置全部走散列校验；历史明文口令在首次登录成功后自动升级
- 列表批量操作：表格行首为勾选框，工具栏「全选」一键全选，删除前二次确认
- 关于系统：构建信息（构建时间、启动时间、运行环境、站点版本、本站地址与门户首页地址）、作者信息、更新日志（默认折叠，最多展示 5 个版本，可展开更多）、运行环境、技术栈、开源致谢、运行日志（可导出反馈）

## 更新日志与版本号

每次迭代对应一个版本号，从 `0.1.0` 开始；文件按版本命名，放在 [`changelog/`](changelog/README.md) 目录。后台「关于系统」页会直接读取这些文件，显示当前版本并可点击查看历史日志，GitHub 与后台读的是同一份内容。

版本号采用三段式 `主.次.修订`，当前处于 `0.x` 阶段（主版本固定为 0，等课设结题或对外发布 1.0 再解锁）：

| 位 | 含义 | 何时 +1 | GitHub 发布类型 |
| --- | --- | --- | --- |
| 主版本 | 架构级里程碑 | 1.0 之后才动 | 正式版 |
| 次版本（中间位） | 一批功能成型、阶段节点 | 修订位满 9 进位，或一次较大的功能整合 | 正式版（Latest） |
| 修订位（末位） | 日常迭代：小改动、修 bug、调样式 | 每完成一批小改动 | 正式版（Latest） |

也就是日常这样走：`0.11.0 → 0.11.1 → 0.11.2 …`，每个版本都是正式版；**修订位到 9 就进位**，`0.11.9` 的下一版是 `0.12.0`，不会出现 `0.11.10`。从 0.11.2 起不再发预发行版：所有对外发布一律是正式版并设为 Latest，试跑在本地起 jar 验证。

> 与业界 SemVer 的对应关系：次位等同 `MINOR`、修订位等同 `PATCH`，唯一差异是修订位只到 9 就进位，好处是第三段永远是一位数字、版本号读起来整齐，代价是与标准 SemVer 的进位点不同。

## 许可协议

本项目采用自定义的 [Personal Learning & Non-Commercial License 1.0](LICENSE)（英文全文）：允许个人学习、复刻、修改、提交 PR 与非商业二次分发，**二次分发需保留作者署名与原仓库地址**；**禁止任何商业用途**，商用须事先获得作者书面授权。

源码、页面与文档中保留了作者署名（anxy · 软件技术1班 · 125616112113）与原仓库地址，复刻时请一并保留，也请勿指示 AI 工具删除这些信息。

## 技术栈

| 分类 | 选型 |
| --- | --- |
| 语言 / 运行时 | Java 21 |
| 后端框架 | Spring Boot 4.2.0、Spring MVC、内嵌 Tomcat（可执行 jar） |
| 持久层 | MyBatis-Plus 3.5.19（`mybatis-plus-spring-boot4-starter`）、HikariCP |
| 数据库 | MySQL 8.4（`utf8mb4`） |
| 前端 | LayUI 2.9.21、原生 HTML / CSS / JavaScript |
| 构建 | Maven 3.9、`spring-boot-maven-plugin`（含 `build-info`） |
| 会话 | HttpSession（`ADMIN_USER`），角色取自 `admin_role`，按角色权限放行 |

## 项目结构

```
demo
├── pom.xml
├── README.md
├── changelog/                            版本更新日志（按版本分文件）
├── docs/images/                          README 界面演示图
└── src/main
    ├── java/com/example/demo
    │   ├── DemoApplication.java          启动类（@MapperScan 四个 mapper 包）
    │   ├── captcha/                      图形验证码生成与校验
    │   ├── classlist/                    栏目模块：entity / mapper / service / controller
    │   ├── message/                      留言与回复模块（含 support/SensitiveWordFilter 违规词过滤）
    │   ├── content/                      健康资讯与公告模块
    │   ├── admin/                        后台账号模块（登录、账号管理、分权）
    │   ├── about/                        构建信息与更新日志接口
    │   └── web/                          页面入口（/、/admin 等路由）
    └── resources
        ├── application.yml               端口、数据源配置
        ├── sensitive/words.txt           违规词库（启动时加载）
        └── static
            ├── index.html                前台首页（单页 + iframe 内容区）
            ├── images/logo.png           站点院徽（AI 重绘版，原校徽留档 logo-school.png）
            ├── images/hero.jpg           首屏大图（默认第一张，另有 hero2.jpg / hero3.jpg 供轮播）
            ├── images/admin-banner.jpg   后台概览横幅
            └── admin
                ├── index.html            后台主页（LayUI 经典布局，访问入口 /admin）
                └── login.html            登录页（账号密码 + 图形验证码）
```

后台在「站点信息」里上传的图片保存在启动目录下的 `uploads/`（通过 `/uploads/**` 访问，已加入 `.gitignore`，不进仓库也不打进 jar）。

## 数据库

库名 `hosi`，建表与示例数据见根目录 `class_list.sql`（留言回复表见其中 `message_reply` 段，角色表见 `admin_role` 段）：

| 表名 | 用途 |
| --- | --- |
| `class_list` | 自定义栏目（名称 + 正文），医院介绍、科室导航、联系我们已拆出 |
| `site_page` | 固定页面正文（`code` = intro / contact） |
| `department` | 科室导航（名称、简介、标签、排序） |
| `site_config` | 站点配置（键值对：导航顺序 `nav_order`、站点名称 `site_name` / `site_name_en`、Logo `site_logo`、轮播图 `hero_images`） |
| `message` | 前台留言（昵称、内容、提交时间） |
| `message_reply` | 留言回复（所属留言、昵称、内容、`is_admin` 是否管理员、时间） |
| `admin_user` | 后台账号（账号、昵称、密码散列、`role_id` 所属角色；`manage_override` 为旧版逐账号开关，已废弃） |
| `admin_role` | 角色（名称、代码、内容模块权限 `perms`、能否管理账号 `can_manage`、是否内置） |
| `admin_permission` | 旧版按账号授权表，仅作历史兼容（角色权限为空时回落读取） |
| `health_article` | 健康资讯（标题、分类、摘要、正文、发布日期） |
| `notice` | 公告（标题、正文、发布日期） |
初始化账号与角色（括号内为昵称）：`root / 123456`（艾诺希雅，超级管理员，全部功能）、`admin / 123456`（陈志远，普通管理员，全部内容模块 + 账号与角色管理）、`admin01 / 123456`（林晓雯，普通管理员）、`admin02 / 123456`（黄俊豪，普通管理员）、`editor / 123456`（苏敏，科室维护：科室导航 + 自定义栏目）、`user01~user03 / 123456`（郑凯 / 何静怡 / 梁俊，分别为健康编辑 / 公告发布 / 留言客服）。登录后可在「账号设置」修改自己的账号与密码，`root` 与 `admin` 可在「用户管理 / 角色管理」里增删账号与角色（密码均以 PBKDF2 散列存储）。

## 接口一览

| 模块 | 接口 | 说明 |
| --- | --- | --- |
| 验证码 | `GET /captcha` | 生成四位图形验证码（PNG），验证码存于会话，校验即失效 |
| 栏目 | `GET /classList/listAll` | 查询全部栏目（返回 `id / class_name / memo`） |
| 栏目 | `POST /classList/add·update·delete` | 新增 / 修改 / 删除栏目（字段 `className`、`memo`、`id`） |
| 栏目 | `POST /classList/deleteBatch` | 批量删除栏目（`ids` 数组） |
| 固定页面 | `GET /site/page` | 读取固定页面正文（`code` = intro / contact） |
| 固定页面 | `GET /site/pageList` | 固定页面列表（需登录） |
| 固定页面 | `POST /site/pageSave` | 保存固定页面标题与正文（需登录，不能新增或删除页面） |
| 站点信息 | `GET /site/profile` | 站点名称、英文名、Logo 与轮播图列表（前台渲染用，未配置返回默认值） |
| 站点信息 | `POST /site/profileSave` | 保存站点名称 / 英文名 / Logo（需登录） |
| 站点信息 | `POST /site/heroSave` | 保存轮播图顺序与启用列表，`reset: true` 恢复默认三张（需登录） |
| 站点信息 | `POST /site/upload` | 上传图片（jpg / jpeg / png / webp / gif，≤ 8MB），返回 `/uploads/...` 地址 |
| 导航 | `GET /site/navOrder` | 前台导航顺序（键数组，未配置时前台按默认顺序） |
| 导航 | `POST /site/navSave` | 保存导航顺序（需登录，`order` 数组） |
| 科室 | `GET /department/list` | 科室列表（含 `tagList`，前台与后台共用） |
| 科室 | `POST /department/add·update·delete·deleteBatch` | 科室增删改与批量删除（需登录） |
| 科室 | `POST /department/sort` | 按传入 `ids` 顺序重写排序（需登录） |
| 留言 | `GET /message/listAll` | 查询留言列表 |
| 留言 | `GET /message/keywords` | 违规词库（前台提交前本地预校验） |
| 留言 | `POST /message/add` | 匿名提交留言（需带 `code` 验证码，命中违规词拒绝） |
| 留言 | `POST /message/update·delete` | 编辑 / 删除留言（后台） |
| 留言 | `POST /message/deleteBatch` | 批量删除留言（`ids` 数组，同时清理其回复） |
| 留言 | `GET /message/board` | 前台留言板分页（`offset` / `limit`，默认 10 条，含每条留言的回复） |
| 回复 | `GET /reply/list` | 某条留言的回复列表（`messageId`） |
| 回复 | `POST /reply/add` | 游客回复（昵称可空，禁止冒用「管理员」，违规词拦截 + 20 秒间隔） |
| 回复 | `GET /reply/adminList` | 后台回复列表（附所属留言摘要，需登录） |
| 回复 | `POST /reply/adminAdd` | 后台以「管理员」身份回复（需登录，违规词拦截） |
| 回复 | `POST /reply/update·delete·deleteBatch` | 后台修改 / 删除 / 批量删除回复（需登录） |
| 账号 | `POST /admin/login·logout` | 登录（需带 `code` 验证码）/ 退出 |
| 账号 | `GET /admin/current` | 当前登录信息（未登录返回 `success: false`） |
| 账号 | `POST /admin/updateAccount` | 修改自己的账号与密码（任意角色） |
| 账号 | `GET /admin/users` | 账号列表（具备管理能力的账号可用，支持分页；全部账号都会列出，超出管辖范围的账号按只读返回） |
| 账号 | `POST /admin/addUser·resetPassword·deleteUser` | 新增（可选角色）/ 重置密码 / 删除账号（管理权限内） |
| 账号 | `POST /admin/updateUser·deleteUsers` | 修改指定账号（含角色）/ 批量删除账号（管理权限内） |
| 角色 | `GET /admin/roles` | 角色列表（名称、代码、内容权限、能否管理账号、账号数） |
| 角色 | `POST /admin/roles/save` | 新增或修改自定义角色及其内容模块权限（需管理权限） |
| 角色 | `POST /admin/roles/delete` | 删除自定义角色（内置角色与仍有账号的角色不可删） |
| 账号 | `GET /admin/stats` | 概览统计（有管理权限时额外返回后台账号数） |
| 关于 | `GET /about/info` | 构建时间、启动时间、JDK 与操作系统版本、当前站点版本 |
| 关于 | `GET /about/changelog` | 站点版本列表与指定版本的更新日志（`version` 参数可省略） |

## 本地运行

1. 准备 MySQL 8（默认库名 `hosi`），按上面的 SQL 建表并插入初始账号；
2. 修改 `src/main/resources/application.yml` 中的数据源账号密码；
3. 启动项目：

   ```bash
   mvn spring-boot:run
   ```

   或打包后运行（jar 内置 Tomcat，具备 Java 21 环境即可）：

   ```bash
   mvn -DskipTests clean package
   java -jar target/demo-0.12.5.jar
   ```

4. 访问地址：
   - 前台：<http://localhost:8080/>
   - 后台登录：<http://localhost:8080/admin/login.html>
   - 后台主页：<http://localhost:8080/admin>

## 开源致谢

- [Spring Boot](https://spring.io/projects/spring-boot) — Apache License 2.0，应用框架与自动装配
- [MyBatis-Plus](https://baomidou.com/) — Apache License 2.0，通用 Mapper 与 CRUD 封装
- [LayUI](https://layui.dev/) — MIT License，后台管理界面组件库
- [MySQL](https://www.mysql.com/) — GPL v2，关系型数据库
- [HikariCP](https://github.com/brettwooldridge/HikariCP) — Apache License 2.0，数据库连接池
- [Sensitive-lexicon](https://github.com/konsheng/Sensitive-lexicon) — MIT License，留言板违规词库来源

站点院徽为 AI 重绘的意象图（原校徽素材留档 `logo-school.png`），院区大图取自公开网络图库，仅用于教学演示，如有版权问题请联系替换。

## 声明

本项目为课程实训作业，页面文案、备案号（粤ICP备 00000000 号 / 粤公网安备 00000000000000 号）、联系电话与医师信息均为示例，不构成任何真实医疗服务承诺。
