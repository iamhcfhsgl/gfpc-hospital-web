-- 广药职附属医院官网 · 数据库初始化脚本（MySQL 8.x / utf8mb4）
-- 说明：用于一次性建表并写入示例数据，执行前请确认库名（默认 hosi）。
-- 作者：anxy · 软件技术1班 · 125616112113 · https://github.com/iamhcfhsgl/gfpc-hospital-web

-- ========== 1. 栏目内容表 ==========
DROP TABLE IF EXISTS CLASS_LIST;

CREATE TABLE CLASS_LIST (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  CLASS_NAME VARCHAR(100) NOT NULL COMMENT '栏目名称',
  MEMO TEXT COMMENT '栏目内容',
  PRIMARY KEY (ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='栏目内容表';

INSERT INTO CLASS_LIST (CLASS_NAME, MEMO) VALUES
('医院介绍', 'XX医院始建于1958年，是国家卫生健康委预算管理医院，素有“南湘雅”美誉。'),
('科室导航', '内科|心血管、呼吸、消化、神经与内分泌系统常见病、多发病的门诊与住院诊疗。|心血管内科,呼吸内科,消化内科,神经内科,内分泌科\n外科|开展普外、骨科与泌尿外科常规手术，配备层流手术室与术后康复团队。|普外科,骨科,泌尿外科\n医技科室|药学、检验、超声影像与放射检查，承担校内实训与临床辅助诊断。|药剂科,医学检验科,超声影像科,放射科\n康复医学科|面向卒中后遗症、骨关节术后人群提供运动治疗、理疗与作业治疗。|运动治疗,物理因子,作业治疗\n儿科|覆盖儿童常见病、多发病与儿童保健，设儿科门诊与新生儿病房。|儿童保健,新生儿,常见病\n妇产科|提供孕产期保健、妇科常见病诊治与产后康复一体化服务。|孕期保健,妇科门诊,产后康复'),
('联系我们', '医院地址：广州市越秀区健康路88号；预约热线：020-8888 1200。');

-- ========== 2. 留言表 ==========
DROP TABLE IF EXISTS MESSAGE;

CREATE TABLE MESSAGE (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  NICKNAME VARCHAR(50) NOT NULL DEFAULT '匿名网友' COMMENT '留言人昵称',
  CONTENT VARCHAR(1000) NOT NULL COMMENT '留言内容',
  CREATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
  PRIMARY KEY (ID),
  KEY IDX_MSG_TIME (CREATE_TIME)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言表';

-- ========== 3. 留言回复表（0.8.2 新增） ==========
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

-- ========== 4. 后台账号表 ==========
DROP TABLE IF EXISTS ADMIN_USER;

CREATE TABLE ADMIN_USER (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  USERNAME VARCHAR(50) NOT NULL COMMENT '登录账号',
  PASSWORD VARCHAR(100) NOT NULL COMMENT '登录密码',
  ROLE VARCHAR(20) NOT NULL DEFAULT 'STAFF' COMMENT '角色：ADMIN 超级管理员 / STAFF 普通管理员',
  PRIMARY KEY (ID),
  UNIQUE KEY UK_ADMIN_NAME (USERNAME)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台账号表';

INSERT INTO ADMIN_USER (USERNAME, PASSWORD, ROLE) VALUES
('admin', '123456', 'ADMIN'),
('doctor1', '123456', 'STAFF');

-- ========== 5. 健康资讯表（0.8.1 新增） ==========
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

-- ========== 6. 公告表（0.8.1 新增） ==========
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
