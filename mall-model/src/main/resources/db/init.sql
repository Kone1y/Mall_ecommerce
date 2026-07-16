-- =============================================
-- Mall 电商系统 数据库初始化脚本
-- 数据库: mall
-- 字符集: utf8mb4
-- =============================================

CREATE DATABASE IF NOT EXISTS `mall` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `mall`;

-- -------------------------------------------
-- 用户模块 (ums: User Member System)
-- -------------------------------------------

-- 前台用户表
CREATE TABLE `ums_member` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(64) NOT NULL COMMENT '用户名',
  `password` VARCHAR(128) NOT NULL COMMENT '密码(BCrypt加密)',
  `nickname` VARCHAR(64) DEFAULT '' COMMENT '昵称',
  `phone` VARCHAR(20) DEFAULT '' COMMENT '手机号',
  `email` VARCHAR(64) DEFAULT '' COMMENT '邮箱',
  `avatar` VARCHAR(256) DEFAULT '' COMMENT '头像URL',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB COMMENT='前台用户表';

-- 后台管理员表
CREATE TABLE `ums_admin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(64) NOT NULL,
  `password` VARCHAR(128) NOT NULL,
  `nickname` VARCHAR(64) DEFAULT '',
  `email` VARCHAR(64) DEFAULT '',
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB COMMENT='后台管理员表';

-- 角色表
CREATE TABLE `ums_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(64) NOT NULL COMMENT '角色名称',
  `code` VARCHAR(64) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(256) DEFAULT '' COMMENT '描述',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='角色表';

-- 管理员-角色关联表
CREATE TABLE `ums_admin_role` (
  `admin_id` BIGINT NOT NULL,
  `role_id` BIGINT NOT NULL,
  PRIMARY KEY (`admin_id`, `role_id`)
) ENGINE=InnoDB COMMENT='管理员角色关联表';

-- 菜单/权限表
CREATE TABLE `ums_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
  `name` VARCHAR(64) NOT NULL COMMENT '菜单名称',
  `path` VARCHAR(256) DEFAULT '' COMMENT '路由路径',
  `component` VARCHAR(256) DEFAULT '' COMMENT '组件路径',
  `icon` VARCHAR(64) DEFAULT '' COMMENT '图标',
  `type` TINYINT NOT NULL COMMENT '类型: 0目录 1菜单 2按钮',
  `permission` VARCHAR(128) DEFAULT '' COMMENT '权限标识',
  `sort` INT DEFAULT 0,
  `visible` TINYINT DEFAULT 1,
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='菜单表';

-- 角色-菜单关联表
CREATE TABLE `ums_role_menu` (
  `role_id` BIGINT NOT NULL,
  `menu_id` BIGINT NOT NULL,
  PRIMARY KEY (`role_id`, `menu_id`)
) ENGINE=InnoDB COMMENT='角色菜单关联表';

-- 商品收藏表
CREATE TABLE `ums_member_product_collection` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `member_id` BIGINT NOT NULL,
  `product_id` BIGINT NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_product` (`member_id`, `product_id`)
) ENGINE=InnoDB COMMENT='商品收藏表';

-- -------------------------------------------
-- 商品模块 (pms: Product Management System)
-- -------------------------------------------

-- 品牌表
CREATE TABLE `pms_brand` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(128) NOT NULL COMMENT '品牌名称',
  `logo` VARCHAR(256) DEFAULT '' COMMENT '品牌Logo',
  `first_letter` VARCHAR(4) DEFAULT '' COMMENT '首字母',
  `sort` INT DEFAULT 0,
  `show_status` TINYINT DEFAULT 1 COMMENT '显示状态',
  `product_count` INT DEFAULT 0 COMMENT '产品数量',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='商品品牌表';

-- 商品分类表
CREATE TABLE `pms_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
  `name` VARCHAR(64) NOT NULL COMMENT '分类名称',
  `level` TINYINT NOT NULL COMMENT '层级: 1一级 2二级 3三级',
  `icon` VARCHAR(256) DEFAULT '',
  `product_count` INT DEFAULT 0,
  `sort` INT DEFAULT 0,
  `show_status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='商品分类表';

-- 商品属性表
CREATE TABLE `pms_attribute` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `name` VARCHAR(64) NOT NULL COMMENT '属性名称',
  `type` TINYINT NOT NULL COMMENT '类型: 0规格 1参数',
  `select_type` TINYINT DEFAULT 0 COMMENT '选择类型: 0唯一 1多选',
  `input_type` TINYINT DEFAULT 0 COMMENT '输入类型: 0文本 1数字 2单选 3多选',
  `options` TEXT COMMENT '可选值(逗号分隔)',
  `sort` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB COMMENT='商品属性表';

-- SPU表 (标准化产品单元)
CREATE TABLE `pms_spu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(256) NOT NULL COMMENT '商品名称',
  `brand_id` BIGINT NOT NULL COMMENT '品牌ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `pic` VARCHAR(256) DEFAULT '' COMMENT '商品主图',
  `album` TEXT COMMENT '商品图片集(JSON)',
  `description` TEXT COMMENT '商品描述(富文本)',
  `detail` TEXT COMMENT '商品详情(富文本)',
  `price` DECIMAL(10,2) NOT NULL COMMENT '基础价格',
  `publish_status` TINYINT DEFAULT 0 COMMENT '上架状态: 0下架 1上架',
  `sort` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_brand` (`brand_id`),
  KEY `idx_category` (`category_id`)
) ENGINE=InnoDB COMMENT='SPU商品表';

-- SKU表 (库存量单位)
CREATE TABLE `pms_sku` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `spu_id` BIGINT NOT NULL COMMENT 'SPU ID',
  `name` VARCHAR(256) NOT NULL COMMENT 'SKU名称',
  `specs` JSON COMMENT '规格值(JSON: {"颜色":"红色","尺码":"XL"})',
  `price` DECIMAL(10,2) NOT NULL COMMENT '销售价格',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `pic` VARCHAR(256) DEFAULT '' COMMENT 'SKU图片',
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_spu_id` (`spu_id`)
) ENGINE=InnoDB COMMENT='SKU商品表';

-- 商品评价表
CREATE TABLE `pms_product_comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `product_id` BIGINT NOT NULL,
  `member_id` BIGINT NOT NULL,
  `order_id` BIGINT NOT NULL,
  `content` TEXT COMMENT '评价内容',
  `star` TINYINT NOT NULL DEFAULT 5 COMMENT '评分1-5',
  `pics` TEXT COMMENT '评价图片(JSON)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB COMMENT='商品评价表';

-- -------------------------------------------
-- 订单模块 (oms: Order Management System)
-- -------------------------------------------

-- 购物车表
CREATE TABLE `oms_cart_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `member_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(256) NOT NULL,
  `product_pic` VARCHAR(256) DEFAULT '',
  `product_sku_id` BIGINT NOT NULL,
  `product_sub_title` VARCHAR(256) DEFAULT '',
  `product_price` DECIMAL(10,2) NOT NULL COMMENT '商品单价',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '购买数量',
  `checked` TINYINT DEFAULT 1 COMMENT '是否选中',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB COMMENT='购物车表';

-- 订单表
CREATE TABLE `oms_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_sn` VARCHAR(64) NOT NULL COMMENT '订单编号',
  `member_id` BIGINT NOT NULL COMMENT '用户ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实际支付金额',
  `freight_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
  `coupon_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠券金额',
  `pay_type` TINYINT DEFAULT 0 COMMENT '支付方式: 0未支付 1支付宝 2微信',
  `status` TINYINT DEFAULT 0 COMMENT '订单状态: 0待支付 1待发货 2已发货 3已完成 4已关闭',
  `pay_time` DATETIME COMMENT '支付时间',
  `delivery_time` DATETIME COMMENT '发货时间',
  `receive_time` DATETIME COMMENT '收货时间',
  `note` VARCHAR(512) DEFAULT '' COMMENT '订单备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_sn` (`order_sn`),
  KEY `idx_member_id` (`member_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB COMMENT='订单表';

-- 订单商品明细表
CREATE TABLE `oms_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL,
  `order_sn` VARCHAR(64) NOT NULL,
  `product_id` BIGINT NOT NULL,
  `product_name` VARCHAR(256) NOT NULL,
  `product_pic` VARCHAR(256) DEFAULT '',
  `product_sku_id` BIGINT NOT NULL,
  `product_price` DECIMAL(10,2) NOT NULL COMMENT '商品单价',
  `product_quantity` INT NOT NULL COMMENT '购买数量',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '小计',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB COMMENT='订单商品明细表';

-- -------------------------------------------
-- 营销模块 (sms: Sales Management System)
-- -------------------------------------------

-- 优惠券表
CREATE TABLE `sms_coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(128) NOT NULL COMMENT '优惠券名称',
  `type` TINYINT NOT NULL COMMENT '类型: 0满减 1直减 2折扣',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '优惠金额/折扣率',
  `min_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '最低消费金额',
  `per_limit` INT DEFAULT 1 COMMENT '每人限领数量',
  `publish_count` INT NOT NULL COMMENT '发行数量',
  `use_count` INT DEFAULT 0 COMMENT '已使用数量',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='优惠券表';

-- 用户优惠券记录表
CREATE TABLE `sms_coupon_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `coupon_id` BIGINT NOT NULL,
  `member_id` BIGINT NOT NULL,
  `order_id` BIGINT COMMENT '使用的订单ID',
  `use_time` DATETIME COMMENT '使用时间',
  `status` TINYINT DEFAULT 0 COMMENT '状态: 0未使用 1已使用 2已过期',
  `get_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB COMMENT='用户优惠券记录表';

-- -------------------------------------------
-- 初始数据
-- -------------------------------------------

-- 默认管理员 (密码: admin123 的BCrypt加密值)
INSERT INTO `ums_admin` (`username`, `password`, `nickname`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', 1);

-- 默认角色
INSERT INTO `ums_role` (`name`, `code`, `description`, `sort`) VALUES
('超级管理员', 'SUPER_ADMIN', '拥有所有权限', 0),
('商品管理员', 'PRODUCT_ADMIN', '管理商品相关功能', 1),
('订单管理员', 'ORDER_ADMIN', '管理订单相关功能', 2);

-- 默认角色分配
INSERT INTO `ums_admin_role` (`admin_id`, `role_id`) VALUES (1, 1);
