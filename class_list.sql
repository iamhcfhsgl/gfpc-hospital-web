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
('nav_order', 'intro,dept,contact,class:1,class:2,class:3,class:4,class:5,health,board'),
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

INSERT INTO ADMIN_ROLE (ID, ROLE_NAME, ROLE_CODE, PERMS, CAN_MANAGE, BUILTIN, SORT_NO) VALUES
(1, 'root', 'ADMIN', 'fixedPage,dept,classList,navOrder,health,notice,message,user,role', 1, 1, 1),
(2, 'admin', 'EDITOR', 'fixedPage,dept,classList,navOrder,health,notice,message,user,role', 1, 1, 2),
(3, 'user', 'STAFF', 'health,notice,message', 0, 1, 3),
(4, '健康编辑', 'HEALTH', 'health', 0, 0, 4),
(5, '公告发布', 'NOTICE', 'notice', 0, 0, 5),
(6, '留言客服', 'MESSAGE', 'message', 0, 0, 6),
(7, '科室维护', 'DEPT', 'dept,classList', 0, 0, 7);

-- ========== 8. 后台账号表 ==========
DROP TABLE IF EXISTS ADMIN_USER;

CREATE TABLE ADMIN_USER (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  USERNAME VARCHAR(50) NOT NULL COMMENT '登录账号',
  PASSWORD VARCHAR(100) NOT NULL COMMENT '登录密码（PBKDF2 摘要，格式 pbkdf2$迭代$盐$摘要）',
  NICKNAME VARCHAR(30) DEFAULT NULL COMMENT '昵称（后台显示名，为空时显示登录账号）',
  ROLE VARCHAR(20) NOT NULL DEFAULT 'STAFF' COMMENT '历史角色字段：ADMIN 超级管理员 / STAFF 其他账号',
  ROLE_ID INT NULL DEFAULT NULL COMMENT '所属角色 ID（ADMIN_ROLE.ID）',
  MANAGE_OVERRIDE TINYINT NULL DEFAULT NULL COMMENT '管理账号与角色：1 允许 / 0 不允许 / NULL 跟随角色',
  PRIMARY KEY (ID),
  UNIQUE KEY UK_ADMIN_NAME (USERNAME)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台账号表';

-- 演示账号密码均为 123456（PBKDF2WithHmacSHA256，120000 次迭代）
-- root 超级管理员；admin / admin01 / admin02 普通管理员；user 普通用户；user01~03 分别挂健康编辑 / 公告发布 / 留言客服
INSERT INTO ADMIN_USER (USERNAME, PASSWORD, NICKNAME, ROLE, ROLE_ID, MANAGE_OVERRIDE) VALUES
('root',    'pbkdf2$120000$TkjpL32avaTLIK+05guFPw==$oqKDoWgIhv4ZlBH4+jOvJZqwqCXy7tDx93WRBXbqN/o=', '艾诺希雅', 'ADMIN', 1, NULL),
('admin',   'pbkdf2$120000$uJxWH5gZrKR2JR5K1bnxJw==$Wrs/cG6qlzd4bEjjIApDZpU3dlYq2E114dGifyOkmC8=', '陈志远', 'STAFF', 2, NULL),
('admin01', 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=', '林晓雯', 'STAFF', 2, NULL),
('admin02', 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=', '黄俊豪', 'STAFF', 2, NULL),
('user',    'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=', '苏敏', 'STAFF', 3, NULL),
('user01',  'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=', '郑凯', 'STAFF', 4, NULL),
('user02',  'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=', '何静怡', 'STAFF', 5, NULL),
('user03',  'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=', '梁俊', 'STAFF', 6, NULL);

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

-- ========== 11. 演示科室 ==========
INSERT INTO `department` (`NAME`, `DESCRIPTION`, `TAGS`, `SORT_ORDER`)
SELECT '康复医学科', '面向术后、脑卒中与运动损伤人群，提供运动治疗、作业治疗与物理因子治疗，帮助患者逐步恢复日常活动能力。',
       '运动康复,术后康复,理疗', 9
WHERE NOT EXISTS (SELECT 1 FROM `department` WHERE `NAME` = '康复医学科');
INSERT INTO `department` (`NAME`, `DESCRIPTION`, `TAGS`, `SORT_ORDER`)
SELECT '中医科', '以针灸、推拿、中药调理为主，结合治未病门诊，为颈肩腰腿痛、失眠与体质调理人群提供中医方案。',
       '针灸,推拿,治未病', 10
WHERE NOT EXISTS (SELECT 1 FROM `department` WHERE `NAME` = '中医科');
INSERT INTO `department` (`NAME`, `DESCRIPTION`, `TAGS`, `SORT_ORDER`)
SELECT '儿科', '开展儿童常见病、多发病诊疗与生长发育评估，设有儿童保健门诊，提供预防接种咨询与喂养指导。',
       '儿童保健,呼吸道疾病,生长发育', 11
WHERE NOT EXISTS (SELECT 1 FROM `department` WHERE `NAME` = '儿科');
INSERT INTO `department` (`NAME`, `DESCRIPTION`, `TAGS`, `SORT_ORDER`)
SELECT '皮肤科', '诊治湿疹、荨麻疹、痤疮与真菌感染等常见皮肤病，可开展过敏原检测与局部物理治疗。',
       '湿疹,过敏原检测,痤疮', 12
WHERE NOT EXISTS (SELECT 1 FROM `department` WHERE `NAME` = '皮肤科');

-- ========== 12. 演示栏目 ==========
INSERT INTO `class_list` (`CLASS_NAME`, `MEMO`)
SELECT '科研教学', '承担学院药学、护理、康复治疗技术等专业的临床见习与实训带教任务，每年接收实习生约 120 人次。院内定期开展病例讨论与用药安全培训，鼓励青年医师参与校级科研课题。'
WHERE NOT EXISTS (SELECT 1 FROM `class_list` WHERE `CLASS_NAME` = '科研教学');
INSERT INTO `class_list` (`CLASS_NAME`, `MEMO`)
SELECT '医保服务', '支持城镇职工医保、城乡居民医保与省内异地就医直接结算。门诊慢特病认定、转诊备案可在门诊一楼医保服务窗口办理，办理时请携带医保卡与身份证。'
WHERE NOT EXISTS (SELECT 1 FROM `class_list` WHERE `CLASS_NAME` = '医保服务');
INSERT INTO `class_list` (`CLASS_NAME`, `MEMO`)
SELECT '交通指引', '院区位于学院北侧，可乘公交至“食品药品学院站”步行约 300 米；自驾导航“广药职附属医院门诊楼”，院内停车位约 180 个，就诊车辆凭挂号单可免费停放 2 小时。'
WHERE NOT EXISTS (SELECT 1 FROM `class_list` WHERE `CLASS_NAME` = '交通指引');

-- ========== 13. 演示健康资讯 ==========
INSERT INTO `health_article` (`title`, `category`, `summary`, `content`, `publish_date`)
SELECT '秋冬季节呼吸道感染的居家防护要点', '健康科普',
       '天气转凉后呼吸道感染明显增多，做好通风、手卫生与规律作息，能挡住大部分轻症。',
       '秋冬季节室内外温差大，呼吸道黏膜防御能力下降，病毒更容易趁虚而入。居家防护可以从三件小事做起：每天开窗通风两到三次，每次不少于 30 分钟；外出回家、饭前便后按七步洗手法洗手；保证每天 7 到 8 小时睡眠，避免连续熬夜。\n\n出现咽痛、低热、轻微咳嗽时，可先居家观察，多饮温水、清淡饮食。若体温持续超过 38.5 摄氏度超过三天，或出现呼吸急促、胸闷、精神差等情况，应及时到院就诊。老人、儿童、孕产妇以及有慢性基础疾病的人群，症状变化往往更快，不建议长时间自行观察。\n\n需要提醒的是，普通感冒多为病毒感染，抗菌药物对病毒无效，不要自行服用。', '2026-12-16'
WHERE NOT EXISTS (SELECT 1 FROM `health_article` WHERE `title` = '秋冬季节呼吸道感染的居家防护要点');

INSERT INTO `health_article` (`title`, `category`, `summary`, `content`, `publish_date`)
SELECT '高血压患者如何正确测量血压', '慢病管理',
       '测量姿势、袖带位置与测量时间都会影响读数，规范操作才能反映真实血压水平。',
       '家庭自测血压建议使用经过认证的上臂式电子血压计，不建议用腕式设备作为判断依据。测量前静坐 5 分钟，避免刚运动、饮咖啡或吸烟后立即测量。\n\n坐姿要求背部有支撑、双脚平放地面，手臂放在桌面上，袖带下缘距肘窝约 2 到 3 厘米，松紧以能插入一指为宜。连续测量两次，间隔 1 分钟，取平均值记录。\n\n建议固定在早晨起床后 1 小时内（排尿后、服药前）和晚上睡前各测一次，连续记录 7 天，就诊时带给医生看。若家庭自测血压多次达到或超过 135/85 mmHg，应尽早就诊评估。血压波动明显或伴随头痛、视物模糊、胸闷时，不要自行加药，及时就医。', '2026-12-12'
WHERE NOT EXISTS (SELECT 1 FROM `health_article` WHERE `title` = '高血压患者如何正确测量血压');

INSERT INTO `health_article` (`title`, `category`, `summary`, `content`, `publish_date`)
SELECT '儿童发热的家庭处理与就医时机', '妇幼保健',
       '发热本身是免疫反应，关键看精神状态；三个月以下婴儿发热需立即就医。',
       '儿童发热最常见的原因是病毒感染，多数在 3 到 5 天内自行缓解。家庭处理以舒适为目标：衣着宽松、少量多次饮水，体温超过 38.5 摄氏度且孩子明显不适时，可按体重使用对乙酰氨基酚或布洛芬，两次用药间隔遵说明书，不交替叠加使用。\n\n不建议用酒精擦浴，也不建议捂汗。判断病情轻重，精神状态比体温数字更重要：能玩、能喝水、退热后精神好转，通常可以先观察。\n\n以下情况请及时就诊：三个月以下婴儿出现发热；持续高热超过三天；出现抽搐、嗜睡、呼吸费力、皮疹、频繁呕吐或尿量明显减少。就诊时请记录发热起始时间、最高体温与用药情况。', '2026-12-08'
WHERE NOT EXISTS (SELECT 1 FROM `health_article` WHERE `title` = '儿童发热的家庭处理与就医时机');

INSERT INTO `health_article` (`title`, `category`, `summary`, `content`, `publish_date`)
SELECT '体检报告上的这些箭头，哪些需要重视', '体检解读',
       '轻度偏离参考值不一定代表疾病，但涉及肝肾功能的持续异常需要复查。',
       '体检报告中的箭头表示结果超出参考范围，参考范围按健康人群统计得出，个体差异、饮食、运动、采血时间都会造成波动。拿到报告先看结论页，再看具体项目。\n\n血脂、尿酸轻度升高，通常先通过 3 个月饮食与运动干预后复查；血常规轻微偏离，若无症状可 2 到 4 周后复查。需要重视的是：转氨酶或肌酐明显升高、血红蛋白持续下降、空腹血糖两次达到 7.0 mmol/L 及以上、肿瘤标志物持续上升。\n\n体检只是筛查，不能替代诊断。发现异常建议携带完整报告到相应专科门诊，由医生结合症状、既往史判断是否需要进一步检查。', '2026-12-05'
WHERE NOT EXISTS (SELECT 1 FROM `health_article` WHERE `title` = '体检报告上的这些箭头，哪些需要重视');

INSERT INTO `health_article` (`title`, `category`, `summary`, `content`, `publish_date`)
SELECT '合理用药：抗菌药物不是消炎药', '用药安全',
       '抗菌药物只对细菌感染有效，感冒、流感等病毒感染使用不仅无效，还可能带来耐药风险。',
       '很多人把抗菌药物统称为“消炎药”，一有发热、咳嗽就想用。实际上抗菌药物针对的是细菌、支原体等病原体，对普通感冒、流感等病毒感染没有治疗作用，也不能缓解发热本身。\n\n不合理使用会带来两类问题：一是药物不良反应，如皮疹、腹泻、肝肾损伤；二是细菌耐药，一旦真正需要时药物效果下降。使用抗菌药物应遵循医生处方，按疗程足量使用，不要症状一好转就自行停药，也不要剩余药留到下次自行服用。\n\n服用期间若出现皮疹、明显腹泻或呼吸困难，应停药并及时就医。儿童、孕妇、哺乳期人群用药需特别告知医生。', '2026-11-28'
WHERE NOT EXISTS (SELECT 1 FROM `health_article` WHERE `title` = '合理用药：抗菌药物不是消炎药');

INSERT INTO `health_article` (`title`, `category`, `summary`, `content`, `publish_date`)
SELECT '长时间看屏幕，如何缓解视疲劳', '健康科普',
       '遵循 20-20-20 原则，配合眨眼训练与户外活动，能明显减轻眼干与酸胀。',
       '持续近距离用眼时，睫状肌长时间紧张，眨眼次数下降，容易出现眼干、酸胀、看远模糊。建议每用眼 20 分钟，抬头看 6 米外的地方 20 秒，这就是常说的 20-20-20 原则。\n\n屏幕亮度与环境光接近，屏幕中心略低于视线 10 到 15 厘米；有意识地完整眨眼，每分钟 15 到 20 次。每天保证 1 到 2 小时户外活动，对儿童青少年延缓近视进展有帮助。\n\n眼干明显时可使用不含防腐剂的人工泪液，避免长期自行使用含血管收缩成分的滴眼液。若出现持续眼痛、视力突然下降、看灯有彩虹圈，应尽快到眼科就诊。', '2026-11-22'
WHERE NOT EXISTS (SELECT 1 FROM `health_article` WHERE `title` = '长时间看屏幕，如何缓解视疲劳');

INSERT INTO `health_article` (`title`, `category`, `summary`, `content`, `publish_date`)
SELECT '糖尿病患者的一日三餐怎么安排', '慢病管理',
       '固定主食量、粗细搭配、先菜后饭，是控制餐后血糖最实用的三个习惯。',
       '糖尿病饮食的核心是总量控制与规律进餐，而不是完全不吃主食。建议把全天主食分配到三餐，粗细搭配，全谷物与杂豆占主食的三分之一左右。\n\n进餐顺序可以调整为：先吃蔬菜，再吃蛋白质类（鱼、蛋、瘦肉、豆制品），最后吃主食，有助于降低餐后血糖上升速度。烹调以蒸、煮、炖为主，减少油炸与浓汤。水果放在两餐之间，每次约一个拳头大小，优先选择苹果、柚子、草莓等。\n\n建议每周监测 2 到 3 次空腹与餐后 2 小时血糖，定期复查糖化血红蛋白。出现心慌、出汗、手抖等低血糖表现时，立即进食 15 克左右含糖食物，15 分钟后复测。', '2026-11-15'
WHERE NOT EXISTS (SELECT 1 FROM `health_article` WHERE `title` = '糖尿病患者的一日三餐怎么安排');

INSERT INTO `health_article` (`title`, `category`, `summary`, `content`, `publish_date`)
SELECT '冬季心脑血管疾病高发，这些信号要警惕', '急救知识',
       '胸痛持续不缓解、突然口角歪斜或一侧肢体无力，应立即拨打 120。',
       '冬季气温下降，血管收缩、血压波动增大，心梗与脑卒中的发生率明显上升。清晨 6 点到 10 点是高峰期，起床动作宜缓，避免猛然起身与用力排便。\n\n需要立即就医的信号包括：胸骨后压榨样疼痛持续 15 分钟以上、伴大汗或放射至左肩；突然一侧口角歪斜、言语含糊、单侧肢体无力；突发剧烈头痛伴呕吐；短暂意识丧失。\n\n等待急救时让患者平卧或半卧、保持呼吸道通畅，不要自行喂水喂药，不要自行驾车前往。脑卒中溶栓治疗有时间窗，越早到院获益越大。有高血压、糖尿病、吸烟史的人群，冬季应规律服药并监测血压。', '2026-11-08'
WHERE NOT EXISTS (SELECT 1 FROM `health_article` WHERE `title` = '冬季心脑血管疾病高发，这些信号要警惕');

-- ========== 14. 演示公告 ==========
INSERT INTO `notice` (`title`, `content`, `publish_date`)
SELECT '2027 年元旦门诊安排通知',
       '元旦假期（2027 年 1 月 1 日至 1 月 3 日）门诊安排如下：1 月 1 日仅开放急诊与发热门诊；1 月 2 日、3 日上午开放内科、外科、儿科普通门诊，下午停诊。检验、放射、超声等辅助科室按门诊开诊时间同步开放。请您合理安排就诊时间。', '2026-12-15'
WHERE NOT EXISTS (SELECT 1 FROM `notice` WHERE `title` = '2027 年元旦门诊安排通知');

INSERT INTO `notice` (`title`, `content`, `publish_date`)
SELECT '门诊楼三层检验科改造施工提示',
       '为改善采血与检验环境，门诊楼三层检验科将于 12 月 20 日至 12 月 27 日进行局部改造。施工期间采血窗口临时调整至二层东侧（原输液区），检验报告可在自助机或公众号查询。施工带来不便，敬请谅解。', '2026-12-11'
WHERE NOT EXISTS (SELECT 1 FROM `notice` WHERE `title` = '门诊楼三层检验科改造施工提示');

INSERT INTO `notice` (`title`, `content`, `publish_date`)
SELECT '关于调整预约挂号放号时间的公告',
       '自 12 月 10 日起，线上预约挂号放号时间由每日 8:00 调整为每日 17:00，可预约未来 7 天号源。已预约成功的号源不变。为减少爽约，如需取消请至少提前 4 小时在线操作，累计爽约 3 次将暂停线上预约功能 30 天。', '2026-12-04'
WHERE NOT EXISTS (SELECT 1 FROM `notice` WHERE `title` = '关于调整预约挂号放号时间的公告');

INSERT INTO `notice` (`title`, `content`, `publish_date`)
SELECT '院区停车区域临时调整通知',
       '因院区北侧道路维修，12 月 1 日至 12 月 20 日北门停车场暂停使用，就诊车辆请从南门进入，停放至门诊楼地下车库。凭当日挂号单或缴费凭证可免费停放 2 小时，超时按标准计费。', '2026-11-25'
WHERE NOT EXISTS (SELECT 1 FROM `notice` WHERE `title` = '院区停车区域临时调整通知');

-- ========== 15. 演示留言 ==========
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '张女士', '请问儿科门诊周末开诊吗？孩子有点发烧，想周六上午带过来看看。', '2026-12-17 09:12:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '请问儿科门诊周末开诊吗%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '匿名网友', '医保卡在你们医院可以直接用吗？异地就医需要先备案吗？', '2026-12-16 15:40:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '医保卡在你们医院可以直接用吗%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '李先生', '上周在药房拿药，窗口排队差不多二十分钟，希望能多开一个窗口，特别是上午。', '2026-12-16 10:05:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '上周在药房拿药%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '陈同学', '想咨询一下暑期志愿者招募，高中生可以报名吗？需要什么材料？', '2026-12-15 19:22:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '想咨询一下暑期志愿者招募%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '匿名网友', '体检套餐在哪里预约？入职体检需要空腹吗？大概多久能拿报告？', '2026-12-15 08:48:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '体检套餐在哪里预约%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '黄阿姨', '住院部电梯太挤了，探视时间能不能错峰安排一下？老人家上下楼不方便。', '2026-12-14 16:30:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '住院部电梯太挤了%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '匿名网友', '网上挂号之后临时有事来不了，怎么取消？会不会算爽约？', '2026-12-13 11:18:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '网上挂号之后临时有事来不了%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '周先生', '停车场怎么收费？就诊的话能免几个小时？', '2026-12-12 14:02:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '停车场怎么收费%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '匿名网友', '皮肤科可以做过敏原检测吗？需要提前预约还是当天挂号就行？', '2026-12-11 09:55:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '皮肤科可以做过敏原检测吗%');
INSERT INTO `message` (`nickname`, `content`, `create_time`)
SELECT '吴女士', '给家里老人开慢病药，需要本人到场吗？可以代开多久的量？', '2026-12-09 10:26:00'
WHERE NOT EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '给家里老人开慢病药%');

-- ========== 16. 演示留言回复 ==========
INSERT INTO `message_reply` (`MESSAGE_ID`, `NICKNAME`, `CONTENT`, `IS_ADMIN`, `CREATE_TIME`)
SELECT (SELECT `id` FROM `message` WHERE `content` LIKE '请问儿科门诊周末开诊吗%' LIMIT 1),
       '管理员', '您好，儿科周六上午 8:00-12:00 有普通门诊，周日停诊。孩子发热建议先测量体温，如精神差或持续高热请直接到急诊分诊台。', 1, '2026-12-17 10:02:00'
WHERE EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '请问儿科门诊周末开诊吗%')
  AND NOT EXISTS (SELECT 1 FROM `message_reply` WHERE `content` LIKE '您好，儿科周六上午%');
INSERT INTO `message_reply` (`MESSAGE_ID`, `NICKNAME`, `CONTENT`, `IS_ADMIN`, `CREATE_TIME`)
SELECT (SELECT `id` FROM `message` WHERE `content` LIKE '医保卡在你们医院可以直接用吗%' LIMIT 1),
       '管理员', '您好，本院支持城镇职工、城乡居民医保及省内异地就医直接结算。跨省异地就医需先在参保地办理备案，具体可咨询门诊一楼医保服务窗口。', 1, '2026-12-16 16:20:00'
WHERE EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '医保卡在你们医院可以直接用吗%')
  AND NOT EXISTS (SELECT 1 FROM `message_reply` WHERE `content` LIKE '您好，本院支持城镇职工%');
INSERT INTO `message_reply` (`MESSAGE_ID`, `NICKNAME`, `CONTENT`, `IS_ADMIN`, `CREATE_TIME`)
SELECT (SELECT `id` FROM `message` WHERE `content` LIKE '上周在药房拿药%' LIMIT 1),
       '匿名网友', '我上次去也是排了很久，希望能改善一下。', 0, '2026-12-16 12:31:00'
WHERE EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '上周在药房拿药%')
  AND NOT EXISTS (SELECT 1 FROM `message_reply` WHERE `content` LIKE '我上次去也是排了很久%');
INSERT INTO `message_reply` (`MESSAGE_ID`, `NICKNAME`, `CONTENT`, `IS_ADMIN`, `CREATE_TIME`)
SELECT (SELECT `id` FROM `message` WHERE `content` LIKE '体检套餐在哪里预约%' LIMIT 1),
       '管理员', '您好，体检可在门诊二楼健康管理中心现场预约，也可电话预约。入职体检需空腹 8 小时以上，常规项目当天下午可取报告，含特殊项目的一般 2 到 3 个工作日。', 1, '2026-12-15 09:30:00'
WHERE EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '体检套餐在哪里预约%')
  AND NOT EXISTS (SELECT 1 FROM `message_reply` WHERE `content` LIKE '您好，体检可在门诊二楼%');
INSERT INTO `message_reply` (`MESSAGE_ID`, `NICKNAME`, `CONTENT`, `IS_ADMIN`, `CREATE_TIME`)
SELECT (SELECT `id` FROM `message` WHERE `content` LIKE '网上挂号之后临时有事来不了%' LIMIT 1),
       '管理员', '您好，可在就诊前通过原预约渠道取消，至少提前 4 小时操作；提前取消不计爽约。累计爽约 3 次会暂停线上预约 30 天。', 1, '2026-12-13 15:10:00'
WHERE EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '网上挂号之后临时有事来不了%')
  AND NOT EXISTS (SELECT 1 FROM `message_reply` WHERE `content` LIKE '您好，可在就诊前通过原预约渠道取消%');
INSERT INTO `message_reply` (`MESSAGE_ID`, `NICKNAME`, `CONTENT`, `IS_ADMIN`, `CREATE_TIME`)
SELECT (SELECT `id` FROM `message` WHERE `content` LIKE '停车场怎么收费%' LIMIT 1),
       '管理员', '您好，院内停车首小时 5 元，其后每小时 2 元；凭当日挂号单或缴费凭证可免费停放 2 小时。北门停车场近期施工，请从南门进入。', 1, '2026-12-12 15:40:00'
WHERE EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '停车场怎么收费%')
  AND NOT EXISTS (SELECT 1 FROM `message_reply` WHERE `content` LIKE '您好，院内停车首小时%');
INSERT INTO `message_reply` (`MESSAGE_ID`, `NICKNAME`, `CONTENT`, `IS_ADMIN`, `CREATE_TIME`)
SELECT (SELECT `id` FROM `message` WHERE `content` LIKE '给家里老人开慢病药%' LIMIT 1),
       '管理员', '您好，慢病长期处方一般需患者本人首次就诊评估，后续代取药请携带患者医保卡、病历与代办人身份证，单次最长可开 12 周药量，具体以接诊医生判断为准。', 1, '2026-12-09 14:05:00'
WHERE EXISTS (SELECT 1 FROM `message` WHERE `content` LIKE '给家里老人开慢病药%')
  AND NOT EXISTS (SELECT 1 FROM `message_reply` WHERE `content` LIKE '您好，慢病长期处方%');


