/*
Navicat MySQL Data Transfer

Source Server         : 集群主节点
Source Server Version : 80200
Source Host           : 192.168.10.180:32132
Source Database       : ky

Target Server Type    : MYSQL
Target Server Version : 80200
File Encoding         : 65001

Date: 2024-01-19 17:37:03
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for ky_card
-- ----------------------------
DROP TABLE IF EXISTS `ky_card`;
CREATE TABLE `ky_card` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '卡名称、类型',
  `price` decimal(10,2) NOT NULL,
  `cycle_time` int DEFAULT '7' COMMENT '一个周期的时间(天)',
  `cycle_max_count` int DEFAULT NULL COMMENT '最大周期数量',
  `production_cycle` int DEFAULT '15' COMMENT '制卡周期(天)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `卡名/类型` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_card
-- ----------------------------
INSERT INTO `ky_card` VALUES ('1', '白金卡', '680.00', '7', '12', '15', '2024-01-17 17:30:35', '2024-01-17 17:32:07', '0');
INSERT INTO `ky_card` VALUES ('2', '黑钻卡', '1280.00', '7', '18', '15', '2024-01-17 17:31:48', '2024-01-17 17:32:09', '0');
INSERT INTO `ky_card` VALUES ('3', '钻石卡', '1980.00', '7', '23', '15', '2024-01-17 17:32:54', null, '0');

-- ----------------------------
-- Table structure for ky_card_cycle_reward_rule
-- ----------------------------
DROP TABLE IF EXISTS `ky_card_cycle_reward_rule`;
CREATE TABLE `ky_card_cycle_reward_rule` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `card_id` int NOT NULL COMMENT '归属卡id',
  `cycle_index` int DEFAULT NULL COMMENT '周期索引,代表第几个周期',
  `cycle_index_reward` decimal(10,2) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `卡索引奖励` (`card_id`,`cycle_index`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=56 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_card_cycle_reward_rule
-- ----------------------------
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('1', '1', '1', '68.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('2', '1', '2', '68.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('3', '1', '3', '68.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('4', '1', '4', '68.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('5', '1', '5', '68.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('6', '1', '6', '68.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('7', '1', '7', '2992.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('8', '1', '8', '81600.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('9', '1', '9', '85000.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('10', '1', '10', '170000.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('11', '1', '11', '170000.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('12', '1', '12', '170000.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('13', '2', '1', '100.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('14', '2', '2', '100.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('15', '2', '3', '100.00', '2024-01-17 17:36:03', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('16', '2', '4', '100.00', '2024-01-17 17:43:00', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('17', '2', '5', '100.00', '2024-01-17 17:43:07', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('18', '2', '6', '100.00', '2024-01-17 17:43:22', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('19', '2', '7', '100.00', '2024-01-17 17:43:28', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('20', '2', '8', '19300.00', '2024-01-17 17:44:06', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('21', '2', '9', '80000.00', '2024-01-17 17:44:21', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('22', '2', '10', '200000.00', '2024-01-17 17:44:37', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('23', '2', '11', '200000.00', '2024-01-17 17:44:47', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('24', '2', '12', '200000.00', '2024-01-17 17:44:47', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('25', '2', '13', '200000.00', '2024-01-17 17:44:47', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('26', '2', '14', '200000.00', '2024-01-17 17:44:47', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('27', '2', '15', '300000.00', '2024-01-17 17:44:47', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('28', '2', '16', '300000.00', '2024-01-17 17:44:47', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('29', '2', '17', '300000.00', '2024-01-17 17:44:47', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('30', '2', '18', '300000.00', '2024-01-17 17:44:47', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('31', '3', '1', '100.00', '2024-01-17 17:46:37', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('32', '3', '2', '100.00', '2024-01-17 17:46:37', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('33', '3', '3', '100.00', '2024-01-17 17:46:37', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('34', '3', '4', '100.00', '2024-01-17 17:46:37', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('35', '3', '5', '100.00', '2024-01-17 17:46:37', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('36', '3', '7', '100.00', '2024-01-17 17:46:37', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('37', '3', '8', '19300.00', '2024-01-17 17:46:37', '2024-01-17 17:48:15', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('40', '3', '9', '80000.00', '2024-01-17 17:46:37', '2024-01-17 17:48:17', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('41', '3', '10', '200000.00', '2024-01-17 17:46:37', null, '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('42', '3', '11', '200000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('43', '3', '12', '200000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('44', '3', '13', '200000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('45', '3', '14', '200000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('46', '3', '15', '300000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('47', '3', '16', '300000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('48', '3', '17', '300000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('49', '3', '18', '300000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('50', '3', '19', '300000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('51', '3', '20', '300000.00', '2024-01-17 17:48:25', '2024-01-17 17:49:48', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('53', '3', '21', '300000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('54', '3', '22', '300000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');
INSERT INTO `ky_card_cycle_reward_rule` VALUES ('55', '3', '23', '380000.00', '2024-01-17 17:48:25', '2024-01-17 17:48:27', '0');

-- ----------------------------
-- Table structure for ky_global_parameter
-- ----------------------------
DROP TABLE IF EXISTS `ky_global_parameter`;
CREATE TABLE `ky_global_parameter` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `jxb_daily_rate` decimal(10,4) DEFAULT '0.0231' COMMENT '日收益',
  `jxb_release_rate` decimal(10,2) DEFAULT '0.08' COMMENT 'jxb余额释放率',
  `jxb_withdrawal_tax_rate` decimal(10,2) DEFAULT '0.06' COMMENT '税率',
  `jxb_withdrawal_min_money` decimal(10,4) DEFAULT '10.0000' COMMENT '最小提现金额',
  `jxb_withdrawal_min_hour` int DEFAULT '9',
  `jxb_withdrawal_max_hour` int DEFAULT '17',
  `sign_in_additional_cycle` int DEFAULT '7' COMMENT '签到额外周期(天)',
  `sign_in_daily_min_reward` decimal(10,2) DEFAULT '1.00' COMMENT '签到最小奖励',
  `sign_in_daily_max_reward` decimal(10,2) DEFAULT '2.20' COMMENT '签到最大奖励',
  `sign_in_cycle_additional_reward` decimal(10,2) DEFAULT '5.00' COMMENT '签到周期额外奖励',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_global_parameter
-- ----------------------------
INSERT INTO `ky_global_parameter` VALUES ('1', '0.0231', '0.08', '0.06', '10.0000', '9', '17', '7', '1.00', '2.20', '5.00', '2024-01-17 10:13:26', null, '0');

-- ----------------------------
-- Table structure for ky_jbj
-- ----------------------------
DROP TABLE IF EXISTS `ky_jbj`;
CREATE TABLE `ky_jbj` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `time_unit` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT 'month' COMMENT '周期，默认月',
  `cycle_payment` decimal(10,2) DEFAULT NULL COMMENT '单位时间内缴费',
  `lasts_payment_min_count` int DEFAULT NULL COMMENT '缴费次数',
  `cycle_obtain` decimal(10,2) DEFAULT NULL COMMENT '单位时间领取金额',
  `cycle_obtain_max_count` int DEFAULT NULL COMMENT '最大领取次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_jbj
-- ----------------------------
INSERT INTO `ky_jbj` VALUES ('1', 'month', '380.00', '3', '7600.00', '60', '2024-01-18 09:29:02', '2024-01-18 09:29:57', '0');

-- ----------------------------
-- Table structure for ky_member_info
-- ----------------------------
DROP TABLE IF EXISTS `ky_member_info`;
CREATE TABLE `ky_member_info` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `level` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '会员层级',
  `team_reward` decimal(10,2) DEFAULT NULL COMMENT '团队奖励',
  `min_achievement` decimal(10,2) DEFAULT NULL COMMENT '最低业绩',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name_u` (`level`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='会员定义';

-- ----------------------------
-- Records of ky_member_info
-- ----------------------------

-- ----------------------------
-- Table structure for ky_product
-- ----------------------------
DROP TABLE IF EXISTS `ky_product`;
CREATE TABLE `ky_product` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `type` int NOT NULL COMMENT '1:到期返本 2:一直有奖励',
  `type_nameZh` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '类型中文名',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '产品名',
  `price` decimal(10,2) NOT NULL,
  `cycle` int NOT NULL DEFAULT '1' COMMENT '固定收益周期（每多少天一次收益）',
  `daily_rate` decimal(10,4) DEFAULT NULL,
  `return_cycle` int DEFAULT NULL COMMENT '返本周期,一直收益的为空',
  `openness_status` tinyint DEFAULT '0' COMMENT '0不开放，1开放',
  `activen_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '激活时间（放开购买）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='xny';

-- ----------------------------
-- Records of ky_product
-- ----------------------------
INSERT INTO `ky_product` VALUES ('1', '1', '新能源类理财产品', '新能源清运车', '300.00', '1', '0.0152', '30', '0', '2024-01-18 09:03:40', '2024-01-18 09:02:18', '2024-01-18 09:03:40', '0');
INSERT INTO `ky_product` VALUES ('2', '1', '新能源类理财产品', '新能源清扫车', '500.00', '1', '0.0161', '45', '0', '2024-01-18 09:03:50', '2024-01-18 09:02:18', '2024-01-18 09:03:50', '0');
INSERT INTO `ky_product` VALUES ('3', '1', '新能源类理财产品', '家电锂电池', '1000.00', '1', '0.0168', '60', '0', '2024-01-18 09:05:41', '2024-01-18 09:02:18', '2024-01-18 09:05:41', '0');
INSERT INTO `ky_product` VALUES ('4', '1', '新能源类理财产品', '电动汽车锂电池', '3000.00', '1', '0.0173', '90', '0', '2024-01-18 09:05:39', '2024-01-18 09:02:18', '2024-01-18 09:05:39', '0');
INSERT INTO `ky_product` VALUES ('5', '1', '新能源类理财产品', '乡村光伏', '5000.00', '1', '0.0186', '120', '0', '2024-01-18 09:05:33', '2024-01-18 09:02:18', '2024-01-18 09:05:33', '0');
INSERT INTO `ky_product` VALUES ('6', '1', '新能源类理财产品', '建设新农村', '10000.00', '1', '0.0205', '30', '0', '2024-01-18 09:05:26', '2024-01-18 09:02:18', '2024-01-18 09:05:26', '0');
INSERT INTO `ky_product` VALUES ('7', '2', '村网建设-乡村振兴', '800', '800.00', '60', null, null, '0', '2024-01-18 09:10:24', '2024-01-18 09:02:18', '2024-01-18 09:10:24', '0');
INSERT INTO `ky_product` VALUES ('8', '2', '村网建设-乡村振兴', '2500', '2500.00', '60', null, null, '0', '2024-01-18 09:10:26', '2024-01-18 09:02:18', '2024-01-18 09:10:26', '0');

-- ----------------------------
-- Table structure for ky_product_cycle_reward_rule
-- ----------------------------
DROP TABLE IF EXISTS `ky_product_cycle_reward_rule`;
CREATE TABLE `ky_product_cycle_reward_rule` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `product_id` int NOT NULL COMMENT '归属卡id',
  `cycle_index` int NOT NULL COMMENT '周期索引,代表第几个周期,最后一个代表最终的周期',
  `daily_income` decimal(10,2) NOT NULL COMMENT '日收益',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_product_cycle_reward_rule
-- ----------------------------
INSERT INTO `ky_product_cycle_reward_rule` VALUES ('1', '7', '1', '16.00', '2024-01-18 09:11:46', null, '0');
INSERT INTO `ky_product_cycle_reward_rule` VALUES ('2', '7', '2', '160.00', '2024-01-18 09:11:46', null, '0');
INSERT INTO `ky_product_cycle_reward_rule` VALUES ('3', '7', '3', '800.00', '2024-01-18 09:11:46', '2024-01-18 09:12:35', '0');
INSERT INTO `ky_product_cycle_reward_rule` VALUES ('4', '7', '4', '1200.00', '2024-01-18 09:11:46', '2024-01-18 09:12:39', '0');
INSERT INTO `ky_product_cycle_reward_rule` VALUES ('5', '8', '1', '50.00', '2024-01-18 09:11:46', null, '0');
INSERT INTO `ky_product_cycle_reward_rule` VALUES ('6', '8', '2', '500.00', '2024-01-18 09:11:46', null, '0');
INSERT INTO `ky_product_cycle_reward_rule` VALUES ('7', '8', '3', '3000.00', '2024-01-18 09:11:46', null, '0');
INSERT INTO `ky_product_cycle_reward_rule` VALUES ('8', '7', '4', '4500.00', '2024-01-18 09:11:46', '2024-01-18 21:35:49', '0');

-- ----------------------------
-- Table structure for ky_promotion
-- ----------------------------
DROP TABLE IF EXISTS `ky_promotion`;
CREATE TABLE `ky_promotion` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `level` int NOT NULL,
  `income_reward` decimal(10,2) NOT NULL COMMENT '收益',
  `ipo_reward` int NOT NULL COMMENT '上市股份数量',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='推广奖励设置\r\n';

-- ----------------------------
-- Records of ky_promotion
-- ----------------------------

-- ----------------------------
-- Table structure for ky_role
-- ----------------------------
DROP TABLE IF EXISTS `ky_role`;
CREATE TABLE `ky_role` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_role
-- ----------------------------

-- ----------------------------
-- Table structure for ky_share
-- ----------------------------
DROP TABLE IF EXISTS `ky_share`;
CREATE TABLE `ky_share` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `price` decimal(10,2) DEFAULT NULL,
  `ipo_count` int DEFAULT NULL COMMENT '上市股份数量',
  `daily_dividends` decimal(10,2) DEFAULT NULL COMMENT '日分红',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  `initial_share_count` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='产品:股份\r\n';

-- ----------------------------
-- Records of ky_share
-- ----------------------------
INSERT INTO `ky_share` VALUES ('1', '300.00', '300000', '3.00', '2024-01-18 09:23:41', '2024-01-18 10:46:40', '0', '3000');
INSERT INTO `ky_share` VALUES ('2', '600.00', '900000', '12.00', '2024-01-18 09:23:41', '2024-01-18 10:46:41', '0', '6000');
INSERT INTO `ky_share` VALUES ('3', '900.00', '1500000', '18.00', '2024-01-18 09:23:41', '2024-01-18 10:46:43', '0', '9000');
INSERT INTO `ky_share` VALUES ('4', '1800.00', '5000000', '48.00', '2024-01-18 09:23:41', '2024-01-18 10:46:46', '0', '18000');

-- ----------------------------
-- Table structure for ky_sign_in
-- ----------------------------
DROP TABLE IF EXISTS `ky_sign_in`;
CREATE TABLE `ky_sign_in` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int DEFAULT NULL,
  `reward` decimal(10,2) DEFAULT NULL COMMENT '签到奖励',
  `additional_reward` decimal(10,2) DEFAULT NULL,
  `sign_in_date` date DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_sign_in
-- ----------------------------

-- ----------------------------
-- Table structure for ky_user_card
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_card`;
CREATE TABLE `ky_user_card` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '购买用户',
  `card_id` int DEFAULT NULL,
  `purchase_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '购买时间',
  `pre_income_time` datetime DEFAULT NULL COMMENT '上一次收益时间',
  `purchase_status` tinyint DEFAULT '1' COMMENT '1:购买中 2:已支付 3:购买完成',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='产品：卡';

-- ----------------------------
-- Records of ky_user_card
-- ----------------------------

-- ----------------------------
-- Table structure for ky_user_card_income
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_card_income`;
CREATE TABLE `ky_user_card_income` (
  `id` int(10) unsigned zerofill NOT NULL AUTO_INCREMENT,
  `user_card_id` int unsigned NOT NULL,
  `card_id` int NOT NULL,
  `income_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `income_cycle_index` int NOT NULL,
  `income` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_user_card_income
-- ----------------------------

-- ----------------------------
-- Table structure for ky_user_info
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_info`;
CREATE TABLE `ky_user_info` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `parent_id` int DEFAULT NULL COMMENT '上级',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'ROLE_MEMBER' COMMENT '角色',
  `member_level` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '普通会员' COMMENT '会员名称',
  `team_achievement` decimal(10,2) DEFAULT '0.00' COMMENT '团队业绩',
  `name` varchar(255) DEFAULT NULL,
  `id_card` varchar(255) DEFAULT NULL,
  `bank_card_number` varchar(255) DEFAULT NULL,
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `invitation_code` varchar(255) DEFAULT NULL,
  `share_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `initial_share` bigint DEFAULT '0' COMMENT '原始股',
  `ipo` bigint DEFAULT '0' COMMENT '上市股',
  `sign_in_income` decimal(10,2) DEFAULT '0.00' COMMENT '签到收益',
  `share_income` decimal(10,2) DEFAULT '0.00' COMMENT '原始股总收益',
  `product_income` decimal(10,2) DEFAULT '0.00' COMMENT '产品总收益',
  `jxb_balance` decimal(10,4) DEFAULT '0.0000' COMMENT 'jxb收益',
  `jxb_balance_incom_rate` decimal(10,4) DEFAULT '0.0231',
  `jbj_income` decimal(10,2) DEFAULT '0.00',
  `card_income` decimal(10,2) DEFAULT '0.00' COMMENT '卡的总收益',
  `cash_balance` decimal(10,2) DEFAULT '0.00' COMMENT '现金',
  `signin_pre_time` datetime DEFAULT NULL COMMENT '上一次签到时间',
  `sign_in_count` int DEFAULT '0' COMMENT '签到次数',
  `signin_lasts_days` int DEFAULT '0' COMMENT '签到持续天数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` int DEFAULT '0' COMMENT '逻辑删除',
  `pre_income_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `账号` (`username`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_user_info
-- ----------------------------
INSERT INTO `ky_user_info` VALUES ('1', null, 'admin', '$2a$10$3gmrGy2rq41cXY8VQ/A0Eet87Hqo/3Euk/AxEqxMZKceGlAh6tPWm', 'ROLE_ADMIN', '铂金会员', '1200.00', '管理员', '211451522165487565', null, '13967341324', '', null, '0', '0', '0.00', '0.00', '0.00', '8.6000', null, '0.00', '0.00', '800.00', '2024-01-18 21:25:27', '0', '0', '2024-01-19 17:19:59', '0', '0', '2024-01-19 17:19:59', '0', '2024-01-11 15:56:18', '2024-01-19 17:19:59', '0', '2024-01-19 17:19:59');

-- ----------------------------
-- Table structure for ky_user_jbj_income
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_jbj_income`;
CREATE TABLE `ky_user_jbj_income` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `jbj_id` int DEFAULT NULL,
  `user_id` int DEFAULT NULL,
  `income` decimal(10,4) DEFAULT NULL COMMENT '小于0缴费，大于0奖励',
  `income_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_user_jbj_income
-- ----------------------------
INSERT INTO `ky_user_jbj_income` VALUES ('6', '1', '1', '-380.0000', '2024-01-19 15:47:49');

-- ----------------------------
-- Table structure for ky_user_jxb_income
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_jxb_income`;
CREATE TABLE `ky_user_jxb_income` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `balance` decimal(10,4) DEFAULT '0.0000' COMMENT '当前前余额(未计算当前收益之前的余额)',
  `income` decimal(10,4) DEFAULT NULL COMMENT '当前收益',
  `type` int NOT NULL COMMENT '收益类型',
  `income_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收益时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='流入健享宝的都算收益,包括自己的余额收益';

-- ----------------------------
-- Records of ky_user_jxb_income
-- ----------------------------

-- ----------------------------
-- Table structure for ky_user_product
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_product`;
CREATE TABLE `ky_user_product` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '用户id',
  `product_id` int NOT NULL COMMENT '产品id',
  `pre_income_time` datetime DEFAULT NULL,
  `purchase_status` tinyint DEFAULT '1' COMMENT '1:购买中 2:已支付 3:购买完成',
  `purchase_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_user_product
-- ----------------------------

-- ----------------------------
-- Table structure for ky_user_product_income
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_product_income`;
CREATE TABLE `ky_user_product_income` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_product_id` int unsigned NOT NULL COMMENT '用户产品id',
  `income_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `income` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_user_product_income
-- ----------------------------

-- ----------------------------
-- Table structure for ky_user_promotion_income
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_promotion_income`;
CREATE TABLE `ky_user_promotion_income` (
  `id` int NOT NULL AUTO_INCREMENT,
  `cost_user_id` int DEFAULT NULL COMMENT '产生消费的用户',
  `cost_user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '消费用户的名字',
  `cost_type` int DEFAULT NULL COMMENT '消费类型',
  `cost_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '消费的东西的名字',
  `cost` decimal(10,2) DEFAULT NULL COMMENT '消费',
  `income_user_id` int DEFAULT NULL COMMENT '产生收益的id',
  `income_user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '产生收益的用户名字',
  `user_team_achievement` decimal(10,2) DEFAULT NULL COMMENT '未计算之前的团队业绩',
  `achievenment_reward` decimal(10,2) DEFAULT '0.00' COMMENT '团队业绩奖',
  `promotion_level` int DEFAULT '0' COMMENT '几级用户产生奖励',
  `promotion_reward` decimal(10,2) DEFAULT NULL COMMENT '推广奖励',
  `ipo` int DEFAULT NULL COMMENT '上市股，只有一级会产生',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_user_promotion_income
-- ----------------------------

-- ----------------------------
-- Table structure for ky_user_share
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_share`;
CREATE TABLE `ky_user_share` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int DEFAULT NULL COMMENT '购买人',
  `share_id` int DEFAULT NULL COMMENT '股份id',
  `pre_income_time` datetime DEFAULT NULL COMMENT '上一次收益时间',
  `purchase_status` tinyint DEFAULT '1' COMMENT '1:购买中 2:已支付 3:购买完成',
  `purchase_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='股份售卖';

-- ----------------------------
-- Records of ky_user_share
-- ----------------------------

-- ----------------------------
-- Table structure for ky_user_share_income
-- ----------------------------
DROP TABLE IF EXISTS `ky_user_share_income`;
CREATE TABLE `ky_user_share_income` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_share_id` int NOT NULL COMMENT '用户原始股id',
  `income_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `income` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of ky_user_share_income
-- ----------------------------
