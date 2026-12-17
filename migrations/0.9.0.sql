-- 0.9.0 升级脚本（已有库升级用；全新部署直接执行根目录 class_list.sql 即可）
-- 作用：新建 site_page / department / site_config，把原先写死的三个栏目迁出 class_list，并给 admin_user 补用户名唯一索引

CREATE TABLE IF NOT EXISTS SITE_PAGE (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  CODE VARCHAR(30) NOT NULL COMMENT '页面标识：intro 医院介绍 / contact 联系我们',
  TITLE VARCHAR(100) NOT NULL COMMENT '页面标题',
  CONTENT TEXT COMMENT '正文（支持换行）',
  UPDATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (ID),
  UNIQUE KEY UK_PAGE_CODE (CODE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='固定页面内容表';

CREATE TABLE IF NOT EXISTS DEPARTMENT (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  NAME VARCHAR(50) NOT NULL COMMENT '科室名称',
  DESCRIPTION VARCHAR(300) DEFAULT NULL COMMENT '一句话简介',
  TAGS VARCHAR(200) DEFAULT NULL COMMENT '细分标签，英文逗号分隔',
  SORT_ORDER INT NOT NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  CREATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室导航表';

CREATE TABLE IF NOT EXISTS SITE_CONFIG (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  CONFIG_KEY VARCHAR(50) NOT NULL COMMENT '配置键',
  CONFIG_VALUE TEXT COMMENT '配置值',
  PRIMARY KEY (ID),
  UNIQUE KEY UK_CONFIG_KEY (CONFIG_KEY)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站点配置表';

INSERT INTO SITE_PAGE (CODE, TITLE, CONTENT) VALUES
('intro', '医院介绍', '广药职附属医院依托广东食品药品职业学院办学资源建设，是集医疗、教学实训、健康宣教、慢病管理于一体的综合性教学附属医院。医院紧扣学校食品、药品、医疗器械、健康管理专业特色，打造“医药护融合”的教学场景，承担学院药学、护理、康复治疗技术、医疗器械维护、健康管理等专业的临床见习、岗位实训、技能考核任务。\n医院现有职工300余人，副高及以上医师、药师、护理骨干40余名；开放床位220张，配套标准化药房、检验、影像、康复实训场地。医院以常见病、多发病诊疗为基础，重点打造合理用药指导、药事咨询、居家慢病用药管理、药品科普特色服务，面向周边社区提供基础诊疗、用药科普、健康筛查等便民服务，秉承“明德精业、循药佑康”院训，兼顾群众基础医疗服务与校内医药类人才培养。'),
('contact', '联系我们', '地址：广州市天河区龙洞北路321号\n电话：020-28854365\n门诊时间：周一至周日 8:00-17:30\n急诊：24小时接诊\n交通指引：科教路西站下车步行300米；院内设有便民候诊区、实训学员专用休息区。\n备注：本院为广东食品药品职业学院专属临床实训基地，可接受学院各医药健康类专业实训跟岗预约。')
ON DUPLICATE KEY UPDATE TITLE = VALUES(TITLE);

INSERT INTO DEPARTMENT (NAME, DESCRIPTION, TAGS, SORT_ORDER) VALUES
('内科', '心血管、呼吸、消化、神经与内分泌系统常见病、多发病的门诊与住院诊疗。', '心血管内科,呼吸内科,消化内科,神经内科,内分泌科', 10),
('外科', '开展普外、骨科与泌尿外科常规手术，配备层流手术室与术后康复团队。', '普外科,骨科,泌尿外科', 20),
('医技科室', '药学、检验、超声影像与放射检查，承担校内实训与临床辅助诊断。', '药剂科,医学检验科,超声影像科,放射科', 30),
('康复医学科', '面向卒中后遗症、骨关节术后人群提供运动治疗、理疗与作业治疗。', '运动治疗,物理因子,作业治疗', 40),
('儿科', '覆盖儿童常见病、多发病与儿童保健，设儿科门诊与新生儿病房。', '儿童保健,新生儿,常见病', 50),
('妇产科', '提供孕产期保健、妇科常见病诊治与产后康复一体化服务。', '孕期保健,妇科门诊,产后康复', 60),
('中医科', '中药调理、针灸推拿与慢病体质干预，兼顾中药学专业实训带教。', '中药调理,针灸,推拿', 70),
('皮肤科', '常见皮肤病、过敏性皮炎与医学护肤指导，配备冷喷与光疗设备。', '过敏门诊,光疗,医学护肤', 80)
ON DUPLICATE KEY UPDATE NAME = VALUES(NAME);

-- 原写死的三个栏目迁出，只保留自建栏目
DELETE FROM CLASS_LIST WHERE CLASS_NAME IN ('医院介绍', '科室导航', '联系我们');

-- 依次按现有自建栏目生成导航顺序（id 请按实际库调整，也可在后台「导航排序」里保存一次覆盖）
INSERT INTO SITE_CONFIG (CONFIG_KEY, CONFIG_VALUE)
SELECT 'nav_order', CONCAT('intro,dept,contact', IFNULL(GROUP_CONCAT(CONCAT(',class:', ID) ORDER BY ID), ''), ',health,notice,board')
FROM CLASS_LIST
ON DUPLICATE KEY UPDATE CONFIG_KEY = VALUES(CONFIG_KEY);

-- 用户名唯一索引（已存在则跳过）
SET @idx := (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'ADMIN_USER' AND index_name = 'UK_ADMIN_NAME');
SET @sql := IF(@idx = 0, 'ALTER TABLE ADMIN_USER ADD UNIQUE KEY UK_ADMIN_NAME (USERNAME)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
