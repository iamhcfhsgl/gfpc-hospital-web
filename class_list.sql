DROP TABLE IF EXISTS CLASS_LIST;

CREATE TABLE CLASS_LIST (
  ID INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  CLASS_NAME VARCHAR(100) NOT NULL COMMENT '栏目名称',
  MEMO TEXT COMMENT '栏目内容',
  PRIMARY KEY (ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='栏目内容表';

INSERT INTO CLASS_LIST (CLASS_NAME, MEMO) VALUES
('医院介绍', 'XX医院始建于1958年，是国家卫生健康委预算管理医院，素有“南湘雅”美誉。'),
('科室导航', '医院开设42个临床科室，涵盖内科、外科、儿科、骨科、妇科等重点学科。'),
('联系我们', '医院地址：广州市越秀区健康路88号；预约热线：020-8888 1200。');
