/*
Navicat MySQL Data Transfer

Source Server         : 软件部测试
Source Server Version : 80039
Source Host           : 192.168.10.180:3306
Source Database       : lt

Target Server Type    : MYSQL
Target Server Version : 80039
File Encoding         : 65001

Date: 2024-09-21 16:50:27
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for lt_fudai
-- ----------------------------
DROP TABLE IF EXISTS `lt_fudai`;
CREATE TABLE `lt_fudai` (
                            `id` int unsigned NOT NULL AUTO_INCREMENT,
                            `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '产品名称',
                            `seed_money` decimal(10,2) DEFAULT NULL COMMENT '本金',
                            `start_money` decimal(10,2) DEFAULT NULL COMMENT '起始奖励',
                            `invite_reward` decimal(10,2) DEFAULT NULL COMMENT '邀约奖励',
                            `purchase_limits` int DEFAULT NULL COMMENT '限购数量',
                            `inventory` int DEFAULT NULL COMMENT '库存(总数-购买数量=库存)',
                            `total` int DEFAULT NULL COMMENT '总数量',
                            `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                            `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                            `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                            PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of lt_fudai
-- ----------------------------
INSERT INTO `lt_fudai` VALUES ('1', '盛世福袋', '380.00', '100000.00', '5000.00', '1', '49981', '50000', '2024-09-12 14:55:21', '2024-09-21 10:08:18', '0');

-- ----------------------------
-- Table structure for lt_fudai_income
-- ----------------------------
DROP TABLE IF EXISTS `lt_fudai_income`;
CREATE TABLE `lt_fudai_income` (
                                   `id` int unsigned NOT NULL AUTO_INCREMENT,
                                   `user_id` int DEFAULT NULL,
                                   `income` int DEFAULT '5000' COMMENT '帮扶额度',
                                   `income_type` tinyint DEFAULT NULL COMMENT '收益类型 1:自己购买 2:邀请奖励',
                                   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                                   `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                   `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of lt_fudai_income
-- ----------------------------
INSERT INTO `lt_fudai_income` VALUES ('1', '1', '100000', '1', '2024-09-20 14:29:36', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('2', '2', '100000', '1', '2024-09-20 14:30:42', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('3', '2', '5000', '2', '2024-09-20 14:30:42', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('4', '2', '100000', '1', '2024-09-20 14:34:29', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('5', '2', '5000', '2', '2024-09-20 14:34:29', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('6', '2', '100000', '1', '2024-09-20 14:39:41', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('7', '2', '5000', '2', '2024-09-20 14:39:41', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('8', '2', '100000', '1', '2024-09-20 14:42:19', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('9', '2', '5000', '2', '2024-09-20 14:42:19', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('10', '2', '100000', '1', '2024-09-20 14:43:46', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('11', '2', '5000', '2', '2024-09-20 14:43:46', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('12', '2', '100000', '1', '2024-09-20 14:47:30', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('13', '2', '5000', '2', '2024-09-20 14:47:30', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('14', '3', '100000', '1', '2024-09-20 14:48:29', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('15', '3', '5000', '2', '2024-09-20 14:48:29', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('16', '5', '100000', '1', '2024-09-20 14:50:36', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('17', '5', '5000', '2', '2024-09-20 14:50:36', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('18', '7', '100000', '1', '2024-09-20 14:56:07', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('19', '7', '5000', '2', '2024-09-20 14:56:07', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('20', '8', '100000', '1', '2024-09-20 14:57:50', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('21', '8', '5000', '2', '2024-09-20 14:57:50', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('22', '8', '100000', '1', '2024-09-20 15:02:18', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('23', '8', '5000', '2', '2024-09-20 15:02:18', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('24', '8', '100000', '1', '2024-09-20 15:11:35', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('25', '8', '5000', '2', '2024-09-20 15:11:35', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('26', '1', '100000', '1', '2024-09-21 08:40:26', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('27', '3', '100000', '1', '2024-09-21 09:06:03', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('28', '3', '5000', '2', '2024-09-21 09:06:03', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('29', '5', '100000', '1', '2024-09-21 09:11:34', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('30', '5', '5000', '2', '2024-09-21 09:11:34', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('31', '7', '100000', '1', '2024-09-21 09:22:44', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('32', '7', '5000', '2', '2024-09-21 09:22:44', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('33', '12', '100000', '1', '2024-09-21 09:54:23', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('34', '12', '5000', '2', '2024-09-21 09:54:23', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('35', '2', '100000', '1', '2024-09-21 10:08:18', null, '0');
INSERT INTO `lt_fudai_income` VALUES ('36', '2', '5000', '2', '2024-09-21 10:08:18', null, '0');

-- ----------------------------
-- Table structure for lt_global_parameter
-- ----------------------------
DROP TABLE IF EXISTS `lt_global_parameter`;
CREATE TABLE `lt_global_parameter` (
                                       `id` int unsigned NOT NULL AUTO_INCREMENT,
                                       `download_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
                                       `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
                                       `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                       `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                                       PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of lt_global_parameter
-- ----------------------------
INSERT INTO `lt_global_parameter` VALUES ('1', 'http://154.88.26.220/apk/kaiyun.apk', '2024-01-17 10:13:26', '2024-04-29 14:08:48', '0');

-- ----------------------------
-- Table structure for lt_licai
-- ----------------------------
DROP TABLE IF EXISTS `lt_licai`;
CREATE TABLE `lt_licai` (
                            `id` int unsigned NOT NULL AUTO_INCREMENT,
                            `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '产品名称',
                            `seed_money` int DEFAULT NULL COMMENT '本金',
                            `period` int DEFAULT NULL COMMENT '周期',
                            `daily_income` int DEFAULT NULL COMMENT '日收益',
                            `fixed_interest` int DEFAULT NULL COMMENT '到期返回',
                            `purchase_limits` int DEFAULT NULL COMMENT '限购数量',
                            `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                            `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                            `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                            PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='理财';

-- ----------------------------
-- Records of lt_licai
-- ----------------------------
INSERT INTO `lt_licai` VALUES ('1', '共富理财', '1000', '100', '25', '10', null, '2024-09-12 14:55:37', '2024-09-21 16:05:29', '0');

-- ----------------------------
-- Table structure for lt_licai_income
-- ----------------------------
DROP TABLE IF EXISTS `lt_licai_income`;
CREATE TABLE `lt_licai_income` (
                                   `id` int unsigned NOT NULL AUTO_INCREMENT,
                                   `user_id` int DEFAULT NULL,
                                   `dayily_income` int DEFAULT NULL,
                                   `prodcut_count` int unsigned DEFAULT NULL COMMENT '产品数量',
                                   `seek_money` int DEFAULT NULL COMMENT '本金',
                                   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                                   `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                   `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of lt_licai_income
-- ----------------------------
INSERT INTO `lt_licai_income` VALUES ('1', '1', '0', '3', null, '2024-09-21 16:03:04', null, '0');
INSERT INTO `lt_licai_income` VALUES ('2', '2', '0', '25', null, '2024-09-21 16:03:04', null, '0');
INSERT INTO `lt_licai_income` VALUES ('3', '5', '0', '30', null, '2024-09-21 16:03:04', null, '0');
INSERT INTO `lt_licai_income` VALUES ('4', '7', '0', '6', null, '2024-09-21 16:03:04', null, '0');
INSERT INTO `lt_licai_income` VALUES ('5', '12', '0', '1', null, '2024-09-21 16:03:04', null, '0');
INSERT INTO `lt_licai_income` VALUES ('6', '1', '75', '3', null, '2024-09-21 16:05:57', null, '0');
INSERT INTO `lt_licai_income` VALUES ('7', '2', '625', '25', null, '2024-09-21 16:05:57', null, '0');
INSERT INTO `lt_licai_income` VALUES ('8', '5', '750', '30', null, '2024-09-21 16:05:57', null, '0');
INSERT INTO `lt_licai_income` VALUES ('9', '7', '150', '6', null, '2024-09-21 16:05:57', null, '0');
INSERT INTO `lt_licai_income` VALUES ('10', '12', '25', '1', null, '2024-09-21 16:05:57', null, '0');
INSERT INTO `lt_licai_income` VALUES ('11', '1', '75', '3', null, '2024-09-21 16:10:07', null, '0');
INSERT INTO `lt_licai_income` VALUES ('12', '2', '625', '25', null, '2024-09-21 16:10:07', null, '0');
INSERT INTO `lt_licai_income` VALUES ('13', '5', '750', '30', null, '2024-09-21 16:10:07', null, '0');
INSERT INTO `lt_licai_income` VALUES ('14', '7', '150', '6', null, '2024-09-21 16:10:07', null, '0');
INSERT INTO `lt_licai_income` VALUES ('15', '12', '25', '1', null, '2024-09-21 16:10:07', null, '0');

-- ----------------------------
-- Table structure for lt_promotion_income
-- ----------------------------
DROP TABLE IF EXISTS `lt_promotion_income`;
CREATE TABLE `lt_promotion_income` (
                                       `id` int unsigned NOT NULL AUTO_INCREMENT,
                                       `transcation_record_id` int DEFAULT NULL,
                                       `income_user_id` int DEFAULT NULL COMMENT '收益用户id',
                                       `income_user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '收益用户名称',
                                       `level` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '层级(铜牌团长、银牌团长、金牌团长、尊耀团长)',
                                       `level_income` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '层级奖励',
                                       `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                                       `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                       `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                                       PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='团队奖励';

-- ----------------------------
-- Records of lt_promotion_income
-- ----------------------------

-- ----------------------------
-- Table structure for lt_share_income
-- ----------------------------
DROP TABLE IF EXISTS `lt_share_income`;
CREATE TABLE `lt_share_income` (
                                   `id` int unsigned NOT NULL AUTO_INCREMENT,
                                   `user_id` int DEFAULT NULL,
                                   `weekly_income` int DEFAULT NULL COMMENT '周收益',
                                   `prodcut_count` int unsigned DEFAULT NULL COMMENT '产品数量',
                                   `share_count` int DEFAULT NULL COMMENT '股权数量',
                                   `seek_money` int DEFAULT NULL COMMENT '本金',
                                   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                                   `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                   `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of lt_share_income
-- ----------------------------
INSERT INTO `lt_share_income` VALUES ('1', '1', '168', '2', '16000', '1600', '2024-09-21 16:10:44', null, '0');
INSERT INTO `lt_share_income` VALUES ('2', '2', '420', '5', '40000', '4000', '2024-09-21 16:10:44', null, '0');
INSERT INTO `lt_share_income` VALUES ('3', '3', '840', '10', '80000', '8000', '2024-09-21 16:10:44', null, '0');
INSERT INTO `lt_share_income` VALUES ('4', '5', '84', '1', '8000', '800', '2024-09-21 16:10:44', null, '0');
INSERT INTO `lt_share_income` VALUES ('5', '7', '84', '1', '8000', '800', '2024-09-21 16:10:44', null, '0');
INSERT INTO `lt_share_income` VALUES ('6', '12', '84', '1', '8000', '800', '2024-09-21 16:10:44', null, '0');

-- ----------------------------
-- Table structure for lt_shareholding
-- ----------------------------
DROP TABLE IF EXISTS `lt_shareholding`;
CREATE TABLE `lt_shareholding` (
                                   `id` int unsigned NOT NULL AUTO_INCREMENT,
                                   `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '产品名称',
                                   `seed_money` decimal(10,2) DEFAULT NULL COMMENT '本金',
                                   `period` int DEFAULT NULL COMMENT '周期,空为永久',
                                   `weekly_income` decimal(10,2) DEFAULT NULL COMMENT '日收益',
                                   `share` int DEFAULT NULL COMMENT '原始股',
                                   `purchase_limits` int DEFAULT NULL COMMENT '限购数量',
                                   `total` int DEFAULT NULL COMMENT '总数量',
                                   `inventory` int DEFAULT NULL COMMENT '库存(总数-购买数量=库存)',
                                   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                                   `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                   `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                                   PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='股权';

-- ----------------------------
-- Records of lt_shareholding
-- ----------------------------
INSERT INTO `lt_shareholding` VALUES ('1', '原始股权', '800.00', null, '84.00', '8000', '10', '80000000', '79839977', '2024-09-12 14:55:56', '2024-09-21 09:50:47', '0');

-- ----------------------------
-- Table structure for lt_sign_in
-- ----------------------------
DROP TABLE IF EXISTS `lt_sign_in`;
CREATE TABLE `lt_sign_in` (
                              `id` int unsigned NOT NULL AUTO_INCREMENT,
                              `user_id` int DEFAULT NULL,
                              `reward` decimal(10,2) DEFAULT NULL COMMENT '签到奖励',
                              `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                              `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                              PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of lt_sign_in
-- ----------------------------
INSERT INTO `lt_sign_in` VALUES ('1', '1', '2.00', '2024-09-21 08:38:55', null, '0');
INSERT INTO `lt_sign_in` VALUES ('2', '2', '2.00', '2024-09-21 08:47:45', null, '0');
INSERT INTO `lt_sign_in` VALUES ('3', '7', '2.00', '2024-09-21 09:21:56', null, '0');

-- ----------------------------
-- Table structure for lt_transaction_records
-- ----------------------------
DROP TABLE IF EXISTS `lt_transaction_records`;
CREATE TABLE `lt_transaction_records` (
                                          `id` int unsigned NOT NULL AUTO_INCREMENT,
                                          `user_id` int DEFAULT NULL COMMENT '产生消费的用户',
                                          `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '消费用户的名字',
                                          `transaction_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '交易名目',
                                          `transaction_money` decimal(10,2) DEFAULT NULL COMMENT '交易金额',
                                          `transaction_status` tinyint DEFAULT NULL COMMENT '交易状态（ 0:发起交易失败 1：交易中 2：交易成功 3：未支付 4交易失败 5交易超时）',
                                          `product_unit_price` int DEFAULT NULL COMMENT '产品单价',
                                          `product_count` int DEFAULT NULL COMMENT '购买的产品数量',
                                          `appOrderNo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '内部订单',
                                          `orderNo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '平台订单',
                                          `level1_user_id` int DEFAULT NULL COMMENT '一级奖励用户id',
                                          `level1_user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '一级奖励用户名字',
                                          `level1_income` decimal(10,2) DEFAULT NULL COMMENT '一级奖励',
                                          `level2_user_id` int DEFAULT NULL COMMENT '二级奖励用户id',
                                          `level2_user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '二级奖励用户名字',
                                          `level2_income` decimal(10,2) DEFAULT NULL COMMENT '二级奖励',
                                          `level3_user_id` int DEFAULT NULL COMMENT '三级奖励用户id',
                                          `level3_user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '三级奖励用户名字',
                                          `level3_income` decimal(10,2) DEFAULT NULL COMMENT '三级奖励',
                                          `remarks` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
                                          `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                                          `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                          `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                                          PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=43 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='团队推广';

-- ----------------------------
-- Records of lt_transaction_records
-- ----------------------------
INSERT INTO `lt_transaction_records` VALUES ('14', '1', '吕运隐', '盛世福袋', '380.00', '2', '380', '1', 'lt_pay_20240921083931_1', '321', null, null, null, null, null, null, null, null, null, '平台支付成功', '2024-09-21 08:39:34', '2024-09-21 08:40:26', '0');
INSERT INTO `lt_transaction_records` VALUES ('15', '1', '吕运隐', '原始股权', '1600.00', '2', '800', '2', 'lt_pay_20240921084131_1', '321', null, null, null, null, null, null, null, null, null, '平台支付成功', '2024-09-21 08:41:34', '2024-09-21 08:42:26', '0');
INSERT INTO `lt_transaction_records` VALUES ('16', '1', '吕运隐', '共富理财', '3000.00', '2', '1000', '3', 'lt_pay_20240921084352_1', '321', null, null, null, null, null, null, null, null, null, '平台支付成功', '2024-09-21 08:43:55', '2024-09-21 08:44:16', '0');
INSERT INTO `lt_transaction_records` VALUES ('17', '2', '魏号琪', '原始股权', '4000.00', '2', '800', '5', 'lt_pay_20240921084759_2', '321', '1', '吕运隐', '600.00', null, null, null, null, null, null, '平台支付成功', '2024-09-21 08:48:02', '2024-09-21 08:48:36', '0');
INSERT INTO `lt_transaction_records` VALUES ('18', '2', '魏号琪', '共富理财', '5000.00', '2', '1000', '5', 'lt_pay_20240921084812_2', '321', '1', '吕运隐', '750.00', null, null, null, null, null, null, '平台支付成功', '2024-09-21 08:48:14', '2024-09-21 08:48:44', '0');
INSERT INTO `lt_transaction_records` VALUES ('19', '3', '陈添嘉', '盛世福袋', '380.00', '2', '380', '1', 'lt_pay_20240921090519_3', '321', '1', '吕运隐', '57.00', null, null, null, null, null, null, '平台支付成功', '2024-09-21 09:05:22', '2024-09-21 09:06:03', '0');
INSERT INTO `lt_transaction_records` VALUES ('20', '3', '陈添嘉', '原始股权', '4000.00', '2', '800', '5', 'lt_pay_20240921090540_3', '321', '1', '吕运隐', '600.00', null, null, null, null, null, null, '平台支付成功', '2024-09-21 09:05:42', '2024-09-21 09:06:12', '0');
INSERT INTO `lt_transaction_records` VALUES ('21', '2', '魏号琪', '共富理财', '10000.00', '2', '1000', '10', 'lt_pay_20240921090548_2', '321', '1', '吕运隐', '1500.00', null, null, null, null, null, null, '平台支付成功', '2024-09-21 09:05:50', '2024-09-21 09:06:18', '0');
INSERT INTO `lt_transaction_records` VALUES ('22', '2', '魏号琪', '共富理财', '10000.00', '2', '1000', '10', 'lt_pay_20240921090624_2', '321', '1', '吕运隐', '1500.00', null, null, null, null, null, null, '平台支付成功', '2024-09-21 09:06:26', '2024-09-21 09:06:44', '0');
INSERT INTO `lt_transaction_records` VALUES ('23', '3', '陈添嘉', '原始股权', '4000.00', '2', '800', '5', 'lt_pay_20240921090627_3', '321', '1', '吕运隐', '600.00', null, null, null, null, null, null, '平台支付成功', '2024-09-21 09:06:29', '2024-09-21 09:06:51', '0');
INSERT INTO `lt_transaction_records` VALUES ('24', '5', '吕紫萌', '盛世福袋', '380.00', '2', '380', '1', 'lt_pay_20240921090952_5', '321', '2', '魏号琪', '57.00', '1', '吕运隐', '11.40', null, null, null, '平台支付成功', '2024-09-21 09:09:54', '2024-09-21 09:11:34', '0');
INSERT INTO `lt_transaction_records` VALUES ('25', '5', '吕紫萌', '原始股权', '800.00', '2', '800', '1', 'lt_pay_20240921091036_5', '321', '2', '魏号琪', '120.00', '1', '吕运隐', '24.00', null, null, null, '平台支付成功', '2024-09-21 09:10:38', '2024-09-21 09:11:46', '0');
INSERT INTO `lt_transaction_records` VALUES ('26', '5', '吕紫萌', '共富理财', '30000.00', '2', '1000', '30', 'lt_pay_20240921091110_5', '321', '2', '魏号琪', '4500.00', '1', '吕运隐', '900.00', null, null, null, '平台支付成功', '2024-09-21 09:11:12', '2024-09-21 09:11:52', '0');
INSERT INTO `lt_transaction_records` VALUES ('27', '7', '蒋责和', '盛世福袋', '380.00', '2', '380', '1', 'lt_pay_20240921092206_7', '321', '5', '吕紫萌', '57.00', '2', '魏号琪', '11.40', '1', '吕运隐', '3.80', '平台支付成功', '2024-09-21 09:22:09', '2024-09-21 09:22:44', '0');
INSERT INTO `lt_transaction_records` VALUES ('28', '7', '蒋责和', '原始股权', '800.00', '2', '800', '1', 'lt_pay_20240921092214_7', '321', '5', '吕紫萌', '120.00', '2', '魏号琪', '24.00', '1', '吕运隐', '8.00', '平台支付成功', '2024-09-21 09:22:16', '2024-09-21 09:22:55', '0');
INSERT INTO `lt_transaction_records` VALUES ('29', '7', '蒋责和', '共富理财', '6000.00', '2', '1000', '6', 'lt_pay_20240921092223_7', '321', '5', '吕紫萌', '900.00', '2', '魏号琪', '180.00', '1', '吕运隐', '60.00', '平台支付成功', '2024-09-21 09:22:26', '2024-09-21 09:23:01', '0');
INSERT INTO `lt_transaction_records` VALUES ('30', '12', '褚菲所', '原始股权', '800.00', '2', '800', '1', 'lt_pay_20240921095033_12', '321', '11', '姜实信', '120.00', '10', '钱身校', '24.00', '9', '钱晨程', '8.00', '平台支付成功', '2024-09-21 09:50:36', '2024-09-21 09:50:47', '0');
INSERT INTO `lt_transaction_records` VALUES ('31', '12', '褚菲所', '共富理财', '1000.00', '2', '1000', '1', 'lt_pay_20240921095212_12', '321', '11', '姜实信', '150.00', '10', '钱身校', '30.00', '9', '钱晨程', '10.00', '平台支付成功', '2024-09-21 09:52:15', '2024-09-21 09:52:28', '0');
INSERT INTO `lt_transaction_records` VALUES ('32', '12', '褚菲所', '盛世福袋', '380.00', '2', '380', '1', 'lt_pay_20240921095409_12', '321', '11', '姜实信', '57.00', '10', '钱身校', '11.40', '9', '钱晨程', '3.80', '平台支付成功', '2024-09-21 09:54:12', '2024-09-21 09:54:24', '0');
INSERT INTO `lt_transaction_records` VALUES ('33', '2', '魏号琪', '盛世福袋', '380.00', '2', '380', '1', 'lt_pay_20240921100803_2', '321', '1', '吕运隐', '57.00', null, null, null, null, null, null, '平台支付成功', '2024-09-21 10:08:06', '2024-09-21 10:08:18', '0');
INSERT INTO `lt_transaction_records` VALUES ('34', '2', '魏号琪', '共富理财', '1000.00', '5', '1000', '1', 'lt_pay_20240921104247_2', null, null, null, null, null, null, null, null, null, null, '交易超时', '2024-09-21 10:42:50', '2024-09-21 10:49:50', '0');
INSERT INTO `lt_transaction_records` VALUES ('35', '2', '魏号琪', '共富理财', '1000.00', '5', '1000', '1', 'lt_pay_20240921110129_2', null, null, null, null, null, null, null, null, null, null, '交易超时', '2024-09-21 11:01:32', '2024-09-21 11:08:32', '0');
INSERT INTO `lt_transaction_records` VALUES ('36', '2', '魏号琪', '共富理财', '1000.00', '5', '1000', '1', 'lt_pay_20240921112704_2', null, null, null, null, null, null, null, null, null, null, '交易超时', '2024-09-21 11:27:06', '2024-09-21 11:34:06', '0');
INSERT INTO `lt_transaction_records` VALUES ('37', '1', '吕运隐', '提现', '108.00', '0', null, null, 'lt_20240921114721_1', null, null, null, null, null, null, null, null, null, null, '提现发起失败', '2024-09-21 11:47:22', null, '0');
INSERT INTO `lt_transaction_records` VALUES ('38', '1', '吕运隐', '提现', '108.00', '0', null, null, 'lt_20240921114820_1', null, null, null, null, null, null, null, null, null, null, '提现发起失败', '2024-09-21 11:48:21', null, '0');
INSERT INTO `lt_transaction_records` VALUES ('39', '1', '吕运隐', '提现', '108.00', '0', null, null, 'lt_20240921152930_1', null, null, null, null, null, null, null, null, null, null, '提现发起失败', '2024-09-21 15:29:31', null, '0');
INSERT INTO `lt_transaction_records` VALUES ('40', '1', '吕运隐', '提现', '108.00', '0', null, null, 'lt_20240921155621_1', null, null, null, null, null, null, null, null, null, null, '提现发起失败', '2024-09-21 15:56:22', null, '0');
INSERT INTO `lt_transaction_records` VALUES ('41', '1', '吕运隐', '提现', '108.00', '0', null, null, 'lt_20240921155815_1', null, null, null, null, null, null, null, null, null, null, '提现发起失败', '2024-09-21 15:58:16', null, '0');
INSERT INTO `lt_transaction_records` VALUES ('42', '1', '吕运隐', '提现', '108.00', '2', null, null, 'lt_20240921155936_1', '867126685129015296', null, null, null, null, null, null, null, null, null, '提现成功', '2024-09-21 15:59:39', '2024-09-21 16:05:34', '0');

-- ----------------------------
-- Table structure for lt_user_bank_card
-- ----------------------------
DROP TABLE IF EXISTS `lt_user_bank_card`;
CREATE TABLE `lt_user_bank_card` (
                                     `id` int unsigned NOT NULL AUTO_INCREMENT,
                                     `number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '号码',
                                     `user_id` int NOT NULL COMMENT '用户id',
                                     `id_card` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
                                     `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
                                     `addr` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '开会地址',
                                     `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '预留手机号',
                                     `type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '哪个银行',
                                     `pay_password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '支付密码',
                                     `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '购买时间',
                                     `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                     `delete_flag` tinyint DEFAULT '0' COMMENT '逻辑删除',
                                     PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户银行卡';

-- ----------------------------
-- Records of lt_user_bank_card
-- ----------------------------
INSERT INTO `lt_user_bank_card` VALUES ('2', '6222020539551452728', '1', '210102199309136888', '吕运隐', '的萨达萨达', '13589225209', '农业', '123456', '2024-09-19 11:27:45', null, '0');
INSERT INTO `lt_user_bank_card` VALUES ('3', '6222024446212562346', '1', '210102199309136888', '吕运隐', '打开了的', '13589225209', '农业', '123456', '2024-09-19 11:27:45', null, '0');

-- ----------------------------
-- Table structure for lt_user_info
-- ----------------------------
DROP TABLE IF EXISTS `lt_user_info`;
CREATE TABLE `lt_user_info` (
                                `id` int unsigned NOT NULL AUTO_INCREMENT,
                                `parent_id` int DEFAULT NULL COMMENT '上级',
                                `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                                `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                                `pay_password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
                                `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'ROLE_MEMBER' COMMENT '角色',
                                `member_level` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '普通会员' COMMENT '会员名称',
                                `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
                                `id_card` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
                                `bank_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '银行卡名字',
                                `bank_card_number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '银行卡号',
                                `bank_addr` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '开户地',
                                `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '手机号码',
                                `phone1` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
                                `invitation_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '邀请码',
                                `sign_in_income` int DEFAULT '0' COMMENT '签到收益',
                                `signin_lasts_days` int DEFAULT '0' COMMENT '签到持续天数',
                                `team_product_income` decimal(10,2) DEFAULT '0.00' COMMENT '产品/团队收益',
                                `withdrawal_balance` decimal(10,2) DEFAULT '0.00' COMMENT '提现余额',
                                `invatetion_active_count` int DEFAULT '0' COMMENT '团队福袋激活数量',
                                `fudai_count` int DEFAULT '0' COMMENT '福袋拥有数量',
                                `fudai_income_daily` int DEFAULT '0' COMMENT '福袋今日新增',
                                `fudai_income` int DEFAULT '0' COMMENT '福袋累计',
                                `lichai_count` int DEFAULT '0' COMMENT '理财数量',
                                `lichai_income_daily` int DEFAULT '0' COMMENT '理财今日收益',
                                `lichai_income` int DEFAULT '0' COMMENT '理财收益',
                                `share_count` int DEFAULT '0',
                                `share_income_daily` int DEFAULT '0',
                                `share_income` int DEFAULT '0',
                                `black_status` tinyint DEFAULT '0' COMMENT '拉黑状态,0正常 1提现拉黑',
                                `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                                `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
                                `delete_flag` int DEFAULT '0' COMMENT '逻辑删除',
                                PRIMARY KEY (`id`) USING BTREE,
                                UNIQUE KEY `账号` (`username`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Records of lt_user_info
-- ----------------------------
INSERT INTO `lt_user_info` VALUES ('1', null, '13589225209', '123456', '234567', 'ROLE_MEMBER', '普通会员', '吕运隐', '210102199309136888', '农业', '6222020539551452728', '的萨达萨达', '13589225209', '13589225209', null, '2', '0', '6989.20', '6883.20', '6', '1', '110000', '110000', '3', '168', '168', '16000', '0', '0', '0', '2024-09-19 11:27:31', '2024-09-21 16:10:44', '0');
INSERT INTO `lt_user_info` VALUES ('2', '1', '15106222061', '123456', null, 'ROLE_MEMBER', '普通会员', '魏号琪', '210102199909284841', null, null, null, '15106222061', null, null, '2', '0', '6562.40', '6564.40', '1', '1', '100000', '100000', '25', '420', '420', '40000', '0', '0', '0', '2024-09-19 16:13:55', '2024-09-21 16:10:44', '0');
INSERT INTO `lt_user_info` VALUES ('3', '1', '13906692195', '123456', null, 'ROLE_MEMBER', '普通会员', '陈添嘉', '210102198109240694', null, null, null, '13906692195', null, null, '0', '0', '840.00', '840.00', '1', '1', '100000', '100000', '0', '840', '840', '80000', '0', '0', '0', '2024-09-19 16:15:05', '2024-09-21 16:10:44', '0');
INSERT INTO `lt_user_info` VALUES ('4', '1', '15891297472', '123456', null, 'ROLE_MEMBER', '普通会员', '姜校证', '21010219950316919X', null, null, null, '15891297472', null, null, '0', '0', '0.00', '0.00', '0', '0', '0', '0', '0', '0', '0', '0', '0', '0', '0', '2024-09-19 16:16:11', null, '0');
INSERT INTO `lt_user_info` VALUES ('5', '2', '13645866356', '123456', null, 'ROLE_MEMBER', '普通会员', '吕紫萌', '210102196305186964', null, null, null, '13645866356', null, null, '0', '0', '2661.00', '2661.00', '3', '1', '105000', '105000', '30', '84', '84', '8000', '0', '0', '0', '2024-09-19 16:17:01', '2024-09-21 16:10:44', '0');
INSERT INTO `lt_user_info` VALUES ('6', '2', '15758804831', '123456', null, 'ROLE_MEMBER', '普通会员', '蒋号民', '210102199706259865', null, null, null, '15758804831', null, null, '0', '0', '0.00', '0.00', '0', '0', '0', '0', '0', '0', '0', '0', '0', '0', '0', '2024-09-19 16:17:45', null, '0');
INSERT INTO `lt_user_info` VALUES ('7', '5', '13545665853', '123456', null, 'ROLE_MEMBER', '普通会员', '蒋责和', '210102196501207283', null, null, null, '13545665853', null, null, '2', '0', '384.00', '386.00', '2', '1', '100000', '100000', '6', '84', '84', '8000', '0', '0', '0', '2024-09-20 14:54:53', '2024-09-21 16:10:44', '0');
INSERT INTO `lt_user_info` VALUES ('8', '7', '15233179040', '123456', null, 'ROLE_MEMBER', '普通会员', '周美构', '210102199006265922', null, null, null, '15233179040', null, null, '0', '0', '0.00', '0.00', '1', '0', '0', '0', '0', '0', '0', '0', '0', '0', '0', '2024-09-20 14:55:56', '2024-09-21 10:07:01', '0');
INSERT INTO `lt_user_info` VALUES ('9', '8', '15250284429', '123456', null, 'ROLE_MEMBER', '普通会员', '钱晨程', '210102198703160603', null, null, null, '15250284429', null, null, '0', '0', '21.80', '21.80', '1', '0', '0', '0', '0', '0', '0', '0', '0', '0', '0', '2024-09-21 09:48:01', '2024-09-21 10:06:59', '0');
INSERT INTO `lt_user_info` VALUES ('10', '9', '13650487216', '123456', null, 'ROLE_MEMBER', '普通会员', '钱身校', '21010219830225000X', null, null, null, '13650487216', null, null, '0', '0', '65.40', '65.40', '1', '0', '0', '0', '0', '0', '0', '0', '0', '0', '0', '2024-09-21 09:48:26', '2024-09-21 10:06:58', '0');
INSERT INTO `lt_user_info` VALUES ('11', '10', '15730338131', '123456', null, 'ROLE_MEMBER', '普通会员', '姜实信', '210102196703116582', null, null, null, '15730338131', null, null, '0', '0', '327.00', '327.00', '1', '0', '5000', '5000', '0', '0', '0', '0', '0', '0', '0', '2024-09-21 09:49:37', '2024-09-21 10:06:57', '0');
INSERT INTO `lt_user_info` VALUES ('12', '11', '13928906958', '123456', null, 'ROLE_MEMBER', '普通会员', '褚菲所', '210102199401186933', null, null, null, '13928906958', null, null, '0', '0', '134.00', '134.00', '1', '1', '100000', '100000', '1', '84', '84', '8000', '0', '0', '0', '2024-09-21 09:50:01', '2024-09-21 16:10:44', '0');
