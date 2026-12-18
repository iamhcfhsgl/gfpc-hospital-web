-- 广药职附属医院官网 · 数据库初始化脚本（MySQL 8.x / utf8mb4）
-- 说明：用于一次性建表并写入示例数据，执行前请确认库名（默认 hosi）。
-- 作者：anxy · 软件技术1班 · 125616112113 · https://github.com/iamhcfhsgl/gfpc-hospital-web

-- ========== 1. 自定义栏目表（医院介绍 / 科室导航 / 联系我们已拆出，不再放这里） ==========
DROP TABLE IF EXISTS CLASS_LIST;

CREATE TABLE CLASS_LIST (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  CLASS_NAME VARCHAR(100) NOT NULL COMMENT '栏目名称',
  MEMO TEXT COMMENT '栏目内容',
  PRIMARY KEY (ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自定义栏目表';

INSERT INTO CLASS_LIST (CLASS_NAME, MEMO) VALUES
('就医指南', '一、挂号方式\n1. 现场自助机：门诊一楼大厅，支持身份证、医保卡、就诊卡。\n2. 线上预约：医院公众号 → 预约挂号 → 选择科室与医生。\n3. 电话预约：020-28854365（工作日 8:00-17:30）。\n\n二、就诊流程\n取号 → 分诊台报到 → 候诊区等待叫号 → 医生诊室就诊 → 缴费 → 检查 / 取药。\n\n三、温馨提示\n1. 首次就诊请携带身份证，在一楼服务台建立就诊档案。\n2. 空腹检查项目请于上午 9:30 前到院。\n3. 检验报告可在自助机或公众号查询打印。'),
('人才招聘', '一、招聘岗位\n1. 临床医师（内科 / 外科 / 儿科）：临床医学专业，本科及以上，取得执业医师资格。\n2. 药师：药学或临床药学专业，本科及以上，有药事服务经验优先。\n3. 护理人员：护理学专业，大专及以上，取得护士执业资格。\n4. 康复治疗师：康复治疗技术专业，熟悉运动治疗与理疗设备操作。\n\n二、应聘方式\n将个人简历、学历证书、资格证书扫描件发送至人事科邮箱：hr@gzyy-demo.edu.cn，邮件主题格式为「应聘岗位 + 姓名 + 毕业院校」。\n\n三、招聘流程\n简历筛选 → 电话通知 → 专业笔试与技能考核 → 面试 → 体检 → 录用。\n\n四、说明\n本院同时接收广东食品药品职业学院医药健康类专业学生的见习与跟岗实训申请，可由学院统一推荐。');

-- ========== 2. 固定页面表（医院介绍 / 联系我们，栏目入口写死在代码里） ==========
DROP TABLE IF EXISTS SITE_PAGE;

CREATE TABLE SITE_PAGE (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  CODE VARCHAR(30) NOT NULL COMMENT '页面标识：intro 医院介绍 / contact 联系我们',
  TITLE VARCHAR(100) NOT NULL COMMENT '页面标题',
  CONTENT TEXT COMMENT '正文（支持换行）',
  UPDATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (ID),
  UNIQUE KEY UK_PAGE_CODE (CODE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='固定页面内容表';

INSERT INTO SITE_PAGE (CODE, TITLE, CONTENT) VALUES
('intro', '医院介绍', '广药职附属医院依托广东食品药品职业学院办学资源建设，是集医疗、教学实训、健康宣教、慢病管理于一体的综合性教学附属医院。医院紧扣学校食品、药品、医疗器械、健康管理专业特色，打造“医药护融合”的教学场景，承担学院药学、护理、康复治疗技术、医疗器械维护、健康管理等专业的临床见习、岗位实训、技能考核任务。\n医院现有职工300余人，副高及以上医师、药师、护理骨干40余名；开放床位220张，配套标准化药房、检验、影像、康复实训场地。医院以常见病、多发病诊疗为基础，重点打造合理用药指导、药事咨询、居家慢病用药管理、药品科普特色服务，面向周边社区提供基础诊疗、用药科普、健康筛查等便民服务，秉承“明德精业、循药佑康”院训，兼顾群众基础医疗服务与校内医药类人才培养。'),
('contact', '联系我们', '地址：广州市天河区龙洞北路321号\n电话：020-28854365\n门诊时间：周一至周日 8:00-17:30\n急诊：24小时接诊\n交通指引：科教路西站下车步行300米；院内设有便民候诊区、实训学员专用休息区。\n备注：本院为广东食品药品职业学院专属临床实训基地，可接受学院各医药健康类专业实训跟岗预约。');

-- ========== 3. 科室导航表 ==========
DROP TABLE IF EXISTS DEPARTMENT;

CREATE TABLE DEPARTMENT (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  NAME VARCHAR(50) NOT NULL COMMENT '科室名称',
  DESCRIPTION VARCHAR(300) DEFAULT NULL COMMENT '一句话简介',
  TAGS VARCHAR(200) DEFAULT NULL COMMENT '细分标签，英文逗号分隔',
  SORT_ORDER INT NOT NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  CREATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室导航表';

INSERT INTO DEPARTMENT (NAME, DESCRIPTION, TAGS, SORT_ORDER) VALUES
('内科', '心血管、呼吸、消化、神经与内分泌系统常见病、多发病的门诊与住院诊疗。', '心血管内科,呼吸内科,消化内科,神经内科,内分泌科', 10),
('外科', '开展普外、骨科与泌尿外科常规手术，配备层流手术室与术后康复团队。', '普外科,骨科,泌尿外科', 20),
('医技科室', '药学、检验、超声影像与放射检查，承担校内实训与临床辅助诊断。', '药剂科,医学检验科,超声影像科,放射科', 30),
('康复医学科', '面向卒中后遗症、骨关节术后人群提供运动治疗、理疗与作业治疗。', '运动治疗,物理因子,作业治疗', 40),
('儿科', '覆盖儿童常见病、多发病与儿童保健，设儿科门诊与新生儿病房。', '儿童保健,新生儿,常见病', 50),
('妇产科', '提供孕产期保健、妇科常见病诊治与产后康复一体化服务。', '孕期保健,妇科门诊,产后康复', 60),
('中医科', '中药调理、针灸推拿与慢病体质干预，兼顾中药学专业实训带教。', '中药调理,针灸,推拿', 70),
('皮肤科', '常见皮肤病、过敏性皮炎与医学护肤指导，配备冷喷与光疗设备。', '过敏门诊,光疗,医学护肤', 80);

-- ========== 4. 站点配置表（导航顺序 / 站点名称与 Logo / 首页轮播） ==========
DROP TABLE IF EXISTS SITE_CONFIG;

CREATE TABLE SITE_CONFIG (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  CONFIG_KEY VARCHAR(50) NOT NULL COMMENT '配置键',
  CONFIG_VALUE TEXT COMMENT '配置值',
  PRIMARY KEY (ID),
  UNIQUE KEY UK_CONFIG_KEY (CONFIG_KEY)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点配置表';

-- nav_order：前台左侧导航顺序；site_name / site_name_en / site_logo：站点标识
-- hero_images：首页轮播图，按顺序用 | 分隔，页面里最多展示 6 张
INSERT INTO SITE_CONFIG (CONFIG_KEY, CONFIG_VALUE) VALUES
('nav_order', 'intro,dept,contact,class:1,class:2,health,board'),
('site_name', '广药职附属医院'),
('site_name_en', 'GYZY AFFILIATED HOSPITAL'),
('site_logo', 'images/logo.png'),
('hero_images', 'images/hero.jpg|images/hero2.jpg|images/hero3.jpg');


-- ========== 5. 留言表 ==========
DROP TABLE IF EXISTS MESSAGE;

CREATE TABLE MESSAGE (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  NICKNAME VARCHAR(50) NOT NULL DEFAULT '匿名网友' COMMENT '留言人昵称',
  CONTENT VARCHAR(1000) NOT NULL COMMENT '留言内容',
  CREATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
  PRIMARY KEY (ID),
  KEY IDX_MSG_TIME (CREATE_TIME)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言表';

-- ========== 6. 留言回复表（0.8.2 新增） ==========
DROP TABLE IF EXISTS MESSAGE_REPLY;

CREATE TABLE MESSAGE_REPLY (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  MESSAGE_ID INT NOT NULL COMMENT '所属留言 ID',
  NICKNAME VARCHAR(50) NOT NULL DEFAULT '匿名网友' COMMENT '回复人昵称',
  CONTENT VARCHAR(1000) NOT NULL COMMENT '回复内容',
  IS_ADMIN TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否管理员回复：1 是，0 否',
  CREATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '回复时间',
  PRIMARY KEY (ID),
  KEY IDX_REPLY_MSG (MESSAGE_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言回复表';

-- ========== 7. 后台角色表（0.12.0 新增） ==========
DROP TABLE IF EXISTS ADMIN_ROLE;

CREATE TABLE ADMIN_ROLE (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  ROLE_NAME VARCHAR(30) NOT NULL COMMENT '角色名称（可自定义）',
  ROLE_CODE VARCHAR(20) NOT NULL COMMENT '角色代码：ADMIN / EDITOR / STAFF 为内置',
  PERMS VARCHAR(500) NOT NULL DEFAULT '' COMMENT '内容模块权限，逗号分隔：fixedPage/dept/classList/navOrder/health/notice/message/user/role',
  CAN_MANAGE TINYINT NOT NULL DEFAULT 0 COMMENT '是否可管理账号与角色：1 是',
  BUILTIN TINYINT NOT NULL DEFAULT 0 COMMENT '是否内置角色：1 是（不可删除）',
  SORT_NO INT NOT NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (ID),
  UNIQUE KEY UK_ROLE_CODE (ROLE_CODE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台角色与内容权限表';

INSERT INTO ADMIN_ROLE (ROLE_NAME, ROLE_CODE, PERMS, CAN_MANAGE, BUILTIN, SORT_NO) VALUES
('超级管理员', 'ADMIN', 'fixedPage,dept,classList,navOrder,health,notice,message,user,role', 1, 1, 1),
('普通管理员', 'EDITOR', 'fixedPage,dept,classList,navOrder,health,notice,message,user,role', 1, 1, 2),
('其他用户', 'STAFF', 'health,notice,message', 0, 1, 3);

-- ========== 8. 后台账号表 ==========
DROP TABLE IF EXISTS ADMIN_USER;

CREATE TABLE ADMIN_USER (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  USERNAME VARCHAR(50) NOT NULL COMMENT '登录账号',
  PASSWORD VARCHAR(100) NOT NULL COMMENT '登录密码（PBKDF2 摘要，格式 pbkdf2$迭代$盐$摘要）',
  ROLE VARCHAR(20) NOT NULL DEFAULT 'STAFF' COMMENT '历史角色字段：ADMIN 超级管理员 / STAFF 其他账号',
  ROLE_ID INT NULL DEFAULT NULL COMMENT '所属角色 ID（ADMIN_ROLE.ID）',
  PRIMARY KEY (ID),
  UNIQUE KEY UK_ADMIN_NAME (USERNAME)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台账号表';

-- 演示账号密码均为 123456（PBKDF2WithHmacSHA256，120000 次迭代，各自随机盐）
INSERT INTO ADMIN_USER (USERNAME, PASSWORD, ROLE, ROLE_ID) VALUES
('admin',   'pbkdf2$120000$TkjpL32avaTLIK+05guFPw==$oqKDoWgIhv4ZlBH4+jOvJZqwqCXy7tDx93WRBXbqN/o=', 'ADMIN', 1),
('doctor2', 'pbkdf2$120000$uJxWH5gZrKR2JR5K1bnxJw==$Wrs/cG6qlzd4bEjjIApDZpU3dlYq2E114dGifyOkmC8=', 'STAFF', 2),
('doctor1', 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=', 'STAFF', 3);

-- ========== 9. 健康资讯表（0.8.1 新增） ==========
DROP TABLE IF EXISTS HEALTH_ARTICLE;

CREATE TABLE HEALTH_ARTICLE (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  TITLE VARCHAR(200) NOT NULL COMMENT '标题',
  CATEGORY VARCHAR(50) DEFAULT NULL COMMENT '分类',
  SUMMARY VARCHAR(500) DEFAULT NULL COMMENT '摘要',
  CONTENT TEXT COMMENT '正文',
  PUBLISH_DATE DATE DEFAULT NULL COMMENT '发布日期',
  CREATE_TIME DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (ID),
  KEY IDX_HEALTH_DATE (PUBLISH_DATE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康资讯表';

INSERT INTO HEALTH_ARTICLE (TITLE, CATEGORY, SUMMARY, CONTENT, PUBLISH_DATE) VALUES
('秋冬季呼吸道疾病高发，这几件事比吃药更重要', '季节防病', '气温骤降，门诊呼吸道感染患者明显增多。规律作息、室内通风与规范洗手，是最省钱也最有效的三道防线。',
 '进入 11 月后，门诊以流感、支原体肺炎和普通感冒为主，儿童与老年人占比最高。\n\n一、勤通风。每天开窗 2—3 次，每次 20 分钟以上，避免长时间密闭空间聚集。\n二、会洗手。流动水加肥皂揉搓 20 秒，外出回家、饭前便后、接触公共物品后都要洗。\n三、戴口罩。出现发热、咳嗽症状时主动佩戴口罩，既是保护自己，也是保护他人。\n四、早就医。持续高热超过 3 天、呼吸急促或精神萎靡，请及时到发热门诊就诊，不要自行叠加服用多种感冒药。', '2026-12-10'),
('用药安全常识：这 5 个服药习惯要尽快改掉', '合理用药', '把药掰开吃、用茶水送服、症状缓解就擅自停药……这些习惯看似小事，却直接影响疗效甚至带来风险。',
 '一、缓释片、肠溶片不可随意掰开或碾碎，破坏剂型会导致药物一次性释放，增加不良反应风险。\n二、不要用茶水、牛奶、果汁送服药物，鞣酸与钙离子都可能影响吸收，温开水最稳妥。\n三、抗生素必须按疗程足量使用，症状好转就停药容易导致细菌耐药与病情反复。\n四、多种复方感冒药不要叠加服用，它们常含相同成分（如对乙酰氨基酚），叠加易造成肝损伤。\n五、家中药品定期清理，注意有效期与储存条件，多数药品需避光、干燥、阴凉保存。', '2026-12-05'),
('慢病管理小课堂：血压怎么量才准', '慢病管理', '测量前静坐 5 分钟、袖带与心脏同高、连续测两次取平均值——三个细节决定血压数值是否可信。',
 '很多居民在家测出的血压与诊室差别很大，往往不是血压计的问题，而是测量方法不规范。\n\n测量前 30 分钟避免吸烟、饮咖啡与剧烈运动，排空膀胱后静坐 5 分钟。\n坐位测量，背部有支撑，双脚平放，上臂裸露，袖带下缘距肘窝 2—3 厘米，松紧以能插入一指为宜，袖带中心与心脏保持同一高度。\n每次测量间隔 1 分钟测 2 次，取平均值记录；建议早晚各测一次，固定时间、固定手臂，便于医生判断趋势。\n若连续多日家庭自测血压 ≥135/85 mmHg，请携带记录到高血压门诊就诊，不要自行增减药量。', '2026-11-28');

-- ========== 10. 公告表（0.8.1 新增） ==========
DROP TABLE IF EXISTS NOTICE;

CREATE TABLE NOTICE (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  TITLE VARCHAR(200) NOT NULL COMMENT '公告标题',
  CONTENT TEXT COMMENT '公告内容',
  PUBLISH_DATE DATE DEFAULT NULL COMMENT '发布日期',
  CREATE_TIME DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (ID),
  KEY IDX_NOTICE_DATE (PUBLISH_DATE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

INSERT INTO NOTICE (TITLE, CONTENT, PUBLISH_DATE) VALUES
('门诊时间调整通知', '自 2026 年 12 月 20 日起，我院门诊挂号时间调整为上午 7:45—11:30、下午 13:45—16:30；周六上午照常开诊，周日及法定节假日停诊。急诊 24 小时开放。给您带来不便，敬请谅解。', '2026-12-15'),
('院内停车与交通指引提示', '院内停车位有限，建议就诊居民优先选择公共交通。自驾车辆请从东门进入，按指引停放至地下车库 B1、B2 层；就诊当日凭挂号凭证可享 2 小时免费停车。', '2026-12-08');
