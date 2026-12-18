-- 0.12.1
-- 1) 账号与角色改英文标签：root / admin / user（内置角色改名，账号改名）
-- 2) admin_user 增加 manage_override：超级管理员逐账号开关「管理账号与角色」能力
-- 3) 补充演示数据：账号、文章、公告、科室、栏目、留言与回复

-- ========== 1. 内置角色改名 ==========
UPDATE `admin_role` SET `role_name` = 'root' WHERE `role_code` = 'ADMIN';
UPDATE `admin_role` SET `role_name` = 'admin' WHERE `role_code` = 'EDITOR';
UPDATE `admin_role` SET `role_name` = 'user'  WHERE `role_code` = 'STAFF';

-- ========== 2. 账号改名（admin → root，doctor2 → admin，doctor1 → user） ==========
UPDATE `admin_user` SET `username` = 'root'  WHERE `username` = 'admin';
UPDATE `admin_user` SET `username` = 'admin' WHERE `username` = 'doctor2';
UPDATE `admin_user` SET `username` = 'user'  WHERE `username` = 'doctor1';

-- ========== 3. 管理能力开关 ==========
SET @has_manage = (SELECT COUNT(*) FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'admin_user' AND COLUMN_NAME = 'manage_override');
SET @ddl = IF(@has_manage = 0,
              'ALTER TABLE `admin_user` ADD COLUMN `manage_override` TINYINT NULL DEFAULT NULL COMMENT ''管理账号与角色：1 允许 / 0 不允许 / NULL 跟随角色'' AFTER `role_id`',
              'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ========== 4. 补充演示账号（密码均为 123456） ==========
INSERT IGNORE INTO `admin_user` (`username`, `password`, `role`, `role_id`, `manage_override`)
SELECT 'admin01', 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=',
       'STAFF', (SELECT `id` FROM `admin_role` WHERE `role_code` = 'EDITOR' LIMIT 1), 0;
INSERT IGNORE INTO `admin_user` (`username`, `password`, `role`, `role_id`, `manage_override`)
SELECT 'admin02', 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=',
       'STAFF', (SELECT `id` FROM `admin_role` WHERE `role_code` = 'EDITOR' LIMIT 1), 1;
INSERT IGNORE INTO `admin_user` (`username`, `password`, `role`, `role_id`)
SELECT 'user01', 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=',
       'STAFF', (SELECT `id` FROM `admin_role` WHERE `role_code` = 'STAFF' LIMIT 1);
INSERT IGNORE INTO `admin_user` (`username`, `password`, `role`, `role_id`)
SELECT 'user02', 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=',
       'STAFF', (SELECT `id` FROM `admin_role` WHERE `role_code` = 'STAFF' LIMIT 1);
INSERT IGNORE INTO `admin_user` (`username`, `password`, `role`, `role_id`)
SELECT 'user03', 'pbkdf2$120000$WUFItcY05e6QMiKAFiLp3g==$pLr9A0d9Sf1WcupAJnT5jX/0gwKQ4HifCXZuPIG0e8w=',
       'STAFF', (SELECT `id` FROM `admin_role` WHERE `role_code` = 'STAFF' LIMIT 1);

-- ========== 5. 补充科室导航 ==========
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

-- ========== 6. 补充自定义栏目 ==========
INSERT INTO `class_list` (`CLASS_NAME`, `MEMO`)
SELECT '科研教学', '承担学院药学、护理、康复治疗技术等专业的临床见习与实训带教任务，每年接收实习生约 120 人次。院内定期开展病例讨论与用药安全培训，鼓励青年医师参与校级科研课题。'
WHERE NOT EXISTS (SELECT 1 FROM `class_list` WHERE `CLASS_NAME` = '科研教学');
INSERT INTO `class_list` (`CLASS_NAME`, `MEMO`)
SELECT '医保服务', '支持城镇职工医保、城乡居民医保与省内异地就医直接结算。门诊慢特病认定、转诊备案可在门诊一楼医保服务窗口办理，办理时请携带医保卡与身份证。'
WHERE NOT EXISTS (SELECT 1 FROM `class_list` WHERE `CLASS_NAME` = '医保服务');
INSERT INTO `class_list` (`CLASS_NAME`, `MEMO`)
SELECT '交通指引', '院区位于学院北侧，可乘公交至“食品药品学院站”步行约 300 米；自驾导航“广药职附属医院门诊楼”，院内停车位约 180 个，就诊车辆凭挂号单可免费停放 2 小时。'
WHERE NOT EXISTS (SELECT 1 FROM `class_list` WHERE `CLASS_NAME` = '交通指引');

-- ========== 7. 补充健康资讯 ==========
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

-- ========== 8. 补充公告 ==========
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

-- ========== 9. 补充前台留言 ==========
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

-- ========== 10. 留言回复 ==========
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

-- ========== 11. 前台导航补上新栏目（仅当导航顺序仍是默认值时重建，避免覆盖手工排序） ==========
UPDATE `site_config`
SET `config_value` = CONCAT('intro,dept,contact,',
                            (SELECT GROUP_CONCAT(CONCAT('class:', `ID`) ORDER BY `ID`) FROM `class_list`),
                            ',health,board')
WHERE `config_key` = 'nav_order'
  AND `config_value` IN ('intro,dept,contact,class:1,class:2,health,board',
                         'intro,dept,contact,class:6,class:7,health,board');
