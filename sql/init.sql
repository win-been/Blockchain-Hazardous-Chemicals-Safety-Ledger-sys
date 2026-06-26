-- 农产品质量追溯系统数据库初始化脚本
-- 数据库：farm_trace

CREATE DATABASE IF NOT EXISTS farm_trace DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE farm_trace;

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `role` varchar(20) NOT NULL COMMENT '角色: farmer/processor/logistics/seller/consumer/regulator',
  `company` varchar(100) DEFAULT NULL COMMENT '所属企业',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 农产品表
DROP TABLE IF EXISTS `farm_product`;
CREATE TABLE `farm_product` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `product_id` varchar(50) NOT NULL COMMENT '产品批次ID',
  `product_name` varchar(100) NOT NULL COMMENT '产品名称',
  `category` varchar(50) DEFAULT NULL COMMENT '类别',
  `origin` varchar(200) DEFAULT NULL COMMENT '产地',
  `farmer_id` varchar(50) DEFAULT NULL COMMENT '农户ID',
  `status` tinyint(4) DEFAULT 0 COMMENT '状态 0-创建 1-种植 2-采摘 3-加工 4-质检 5-物流 6-销售',
  `tx_hash` varchar(100) DEFAULT NULL COMMENT '上链交易哈希',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农产品表';

-- 溯源记录表
DROP TABLE IF EXISTS `trace_record`;
CREATE TABLE `trace_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `product_id` varchar(50) NOT NULL COMMENT '产品批次ID',
  `operator` varchar(50) NOT NULL COMMENT '操作人',
  `role` varchar(20) NOT NULL COMMENT '角色',
  `action` varchar(50) NOT NULL COMMENT '操作类型',
  `data` text COMMENT '详细数据JSON',
  `tx_hash` varchar(100) DEFAULT NULL COMMENT '交易哈希',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源记录表';

-- 初始化用户数据（密码为123456的MD5）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `company`, `phone`) VALUES
('farmer01', 'e10adc3949ba59abbe56e057f20f883e', '张大山', 'farmer', '绿源生态农场', '13800001001'),
('processor01', 'e10adc3949ba59abbe56e057f20f883e', '李加工', 'processor', '鲜美食品加工厂', '13800002001'),
('logistics01', 'e10adc3949ba59abbe56e057f20f883e', '王运输', 'logistics', '顺达冷链物流', '13800003001'),
('seller01', 'e10adc3949ba59abbe56e057f20f883e', '赵销售', 'seller', '永辉超市渝北店', '13800004001'),
('consumer01', 'e10adc3949ba59abbe56e057f20f883e', '钱消费', 'consumer', NULL, '13800005001'),
('regulator01', 'e10adc3949ba59abbe56e057f20f883e', '孙监管', 'regulator', '重庆市农业农村委员会', '13800006001');
