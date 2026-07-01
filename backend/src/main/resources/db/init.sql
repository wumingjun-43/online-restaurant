-- ============================================
-- 在线餐饮店铺平台 - 数据库初始化脚本
-- 版本: V1.0
-- 日期: 2026-06-29
-- 数据库: MySQL 8.0+
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS online_restaurant
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE online_restaurant;

-- ============================================
-- 一、系统管理表
-- ============================================

-- 1. 系统管理员表
CREATE TABLE `system_user` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号码',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `role_id` BIGINT DEFAULT NULL COMMENT '角色ID',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统管理员表';

-- 2. 角色表（RBAC权限管理）
CREATE TABLE `system_role` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称（如：超级管理员、商家审核员、客服）',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码（如：SUPER_ADMIN、MERCHANT_REVIEWER）',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- 3. 权限/菜单表（RBAC权限管理）
CREATE TABLE `system_permission` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID（0表示顶级）',
  `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称（如：用户管理、商家管理）',
  `permission_code` VARCHAR(100) DEFAULT NULL COMMENT '权限编码（如：user:list、merchant:add）',
  `type` TINYINT DEFAULT 1 COMMENT '类型：1-菜单 2-按钮 3-接口',
  `path` VARCHAR(255) DEFAULT NULL COMMENT '路由路径或接口路径',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统权限/菜单表';

-- 4. 系统配置表
CREATE TABLE `sys_config` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键名（如：platform_commission_rate）',
  `config_value` VARCHAR(500) DEFAULT NULL COMMENT '配置值',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '配置描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-停用 1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- ============================================
-- 二、用户相关表
-- ============================================

-- 5. 用户表（顾客端）
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号码（登录账号）',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `password` VARCHAR(255) DEFAULT NULL COMMENT '密码（BCrypt加密）',
  `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `points` INT DEFAULT 0 COMMENT '会员积分',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表（顾客端）';

-- 6. 收货地址表
CREATE TABLE `delivery_address` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
  `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
  `district` VARCHAR(50) DEFAULT NULL COMMENT '区县',
  `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址（街道门牌号等）',
  `latitude` DECIMAL(10, 6) DEFAULT NULL COMMENT '纬度',
  `longitude` DECIMAL(10, 6) DEFAULT NULL COMMENT '经度',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址：0-否 1-是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_default` (`user_id`, `is_default`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';

-- ============================================
-- 三、商家相关表
-- ============================================

-- 7. 商家表
CREATE TABLE `merchant` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `name` VARCHAR(100) NOT NULL COMMENT '店铺名称',
  `logo` VARCHAR(500) DEFAULT NULL COMMENT '店铺Logo URL',
  `description` TEXT DEFAULT NULL COMMENT '店铺简介',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '店铺地址',
  `latitude` DECIMAL(10, 6) DEFAULT NULL COMMENT '纬度（用于地图定位）',
  `longitude` DECIMAL(10, 6) DEFAULT NULL COMMENT '经度（用于地图定位）',
  `delivery_radius` DECIMAL(5, 2) DEFAULT 3.00 COMMENT '配送半径（公里）',
  `delivery_fee` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '配送费',
  `min_order_amount` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '起送金额',
  `average_rating` DECIMAL(3, 2) DEFAULT 5.00 COMMENT '平均评分',
  `total_sales` INT DEFAULT 0 COMMENT '总销量',
  `business_status` TINYINT DEFAULT 1 COMMENT '营业状态：0-打烊 1-营业中',
  `business_hours_start` VARCHAR(10) DEFAULT '09:00' COMMENT '营业时间开始',
  `business_hours_end` VARCHAR(10) DEFAULT '21:00' COMMENT '营业时间结束',
  `approval_status` TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核 1-已通过 2-已拒绝',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_approval_status` (`approval_status`),
  KEY `idx_business_status` (`business_status`),
  KEY `idx_average_rating` (`average_rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家表';

-- 8. 菜品分类表
CREATE TABLE `menu_category` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `merchant_id` BIGINT NOT NULL COMMENT '所属商家ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称（如：热菜、凉菜、汤品、饮品）',
  `sort_order` INT DEFAULT 0 COMMENT '排序权重（数字越小越靠前）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_sort_order` (`merchant_id`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜品分类表';

-- 9. 菜品表
CREATE TABLE `menu_item` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `merchant_id` BIGINT NOT NULL COMMENT '所属商家ID',
  `category_id` BIGINT NOT NULL COMMENT '所属分类ID',
  `name` VARCHAR(100) NOT NULL COMMENT '菜品名称',
  `description` TEXT DEFAULT NULL COMMENT '菜品描述',
  `image` VARCHAR(500) DEFAULT NULL COMMENT '主图URL',
  `images` TEXT DEFAULT NULL COMMENT '多图URL，逗号分隔',
  `price` DECIMAL(10, 2) NOT NULL COMMENT '价格',
  `original_price` DECIMAL(10, 2) DEFAULT NULL COMMENT '原价（用于显示折扣）',
  `sales` INT DEFAULT 0 COMMENT '月销量',
  `rating` DECIMAL(3, 2) DEFAULT 5.00 COMMENT '评分',
  `stock` INT DEFAULT -1 COMMENT '库存：-1表示不限',
  `tags` VARCHAR(255) DEFAULT NULL COMMENT '标签，逗号分隔（如：辣,推荐,新品）',
  `is_recommended` TINYINT DEFAULT 0 COMMENT '是否推荐：0-否 1-是',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_is_recommended` (`is_recommended`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜品表';

-- 10. 菜品规格表（支持多规格如大小份、辣度等）
CREATE TABLE `menu_item_spec` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `menu_item_id` BIGINT NOT NULL COMMENT '所属菜品ID',
  `spec_name` VARCHAR(50) NOT NULL COMMENT '规格名称（如：大份/中份/小份 或 辣度）',
  `spec_value` VARCHAR(100) NOT NULL COMMENT '规格值（如：大份、中份、小份 或 微辣、中辣、特辣）',
  `price_adjustment` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '价格调整（相对于基础价格的差价）',
  `stock` INT DEFAULT -1 COMMENT '库存：-1表示不限',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_menu_item_id` (`menu_item_id`),
  KEY `idx_sort_order` (`menu_item_id`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜品规格表';

-- ============================================
-- 四、购物车与收藏
-- ============================================

-- 11. 购物车表
CREATE TABLE `cart` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `merchant_id` BIGINT NOT NULL COMMENT '商家ID（用于判断是否跨店）',
  `menu_item_id` BIGINT NOT NULL COMMENT '菜品ID',
  `spec_ids` VARCHAR(500) DEFAULT NULL COMMENT '选中的规格ID列表，逗号分隔',
  `quantity` INT DEFAULT 1 COMMENT '数量',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注（如：不要葱）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_item_spec` (`user_id`, `merchant_id`, `menu_item_id`, `spec_ids`(191)),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- 12. 收藏表
CREATE TABLE `favorite` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `merchant_id` BIGINT NOT NULL COMMENT '收藏的商家ID',
  `menu_item_id` BIGINT DEFAULT 0 COMMENT '收藏的菜品ID（0表示收藏商家）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_favorite` (`user_id`, `merchant_id`, `menu_item_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- ============================================
-- 五、订单相关表
-- ============================================

-- 13. 订单表
CREATE TABLE `orders` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号（全局唯一）',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `merchant_id` BIGINT NOT NULL COMMENT '商家ID',
  `rider_id` BIGINT DEFAULT 0 COMMENT '骑手ID（0表示未分配）',
  `total_amount` DECIMAL(10, 2) NOT NULL COMMENT '订单总金额（菜品总价）',
  `delivery_fee` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '配送费',
  `discount_amount` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '优惠金额',
  `actual_amount` DECIMAL(10, 2) NOT NULL COMMENT '实付金额',
  `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式：wechat/alipay/balance',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `order_status` TINYINT DEFAULT 0 COMMENT '订单状态：0-待支付 1-待商家确认 2-制作中 3-待取餐 4-配送中 5-已完成 6-已取消',
  `cancel_reason` VARCHAR(255) DEFAULT NULL COMMENT '取消原因',
  `delivery_address` VARCHAR(500) NOT NULL COMMENT '收货地址',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '订单备注',
  `estimated_delivery_time` DATETIME DEFAULT NULL COMMENT '预计送达时间',
  `actual_delivery_time` DATETIME DEFAULT NULL COMMENT '实际送达时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_rider_id` (`rider_id`),
  KEY `idx_order_status` (`order_status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 14. 订单明细表
CREATE TABLE `order_item` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `menu_item_id` BIGINT NOT NULL COMMENT '菜品ID',
  `menu_item_name` VARCHAR(100) NOT NULL COMMENT '菜品名称（冗余存储，防止菜品被删除后无法查看）',
  `image` VARCHAR(500) DEFAULT NULL COMMENT '菜品图片',
  `price` DECIMAL(10, 2) NOT NULL COMMENT '单价',
  `quantity` INT NOT NULL COMMENT '数量',
  `spec_ids` VARCHAR(500) DEFAULT NULL COMMENT '规格ID列表',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_menu_item_id` (`menu_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- ============================================
-- 六、优惠券相关表
-- ============================================

-- 15. 优惠券表
CREATE TABLE `coupon` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称（如：满30减5）',
  `type` TINYINT NOT NULL COMMENT '类型：1-满减券 2-折扣券 3-无门槛券',
  `discount_value` DECIMAL(10, 2) NOT NULL COMMENT '优惠金额（满减/无门槛）或折扣率（折扣券如0.8表示8折）',
  `min_amount` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '最低消费金额（满减券需要）',
  `total_count` INT DEFAULT 0 COMMENT '发放总量（0表示不限）',
  `issued_count` INT DEFAULT 0 COMMENT '已发放数量',
  `valid_from` DATETIME NOT NULL COMMENT '有效期开始',
  `valid_to` DATETIME NOT NULL COMMENT '有效期结束',
  `merchant_id` BIGINT DEFAULT 0 COMMENT '适用商家ID（0表示全场通用）',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_valid_time` (`valid_from`, `valid_to`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- 16. 用户优惠券关联表
CREATE TABLE `user_coupon` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-未使用 1-已使用 2-已过期',
  `order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID（使用时的订单）',
  `used_time` DATETIME DEFAULT NULL COMMENT '使用时间',
  `expire_time` DATETIME NOT NULL COMMENT '过期时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`),
  KEY `idx_status` (`status`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券关联表';

-- ============================================
-- 七、评价相关表
-- ============================================

-- 17. 评价表
CREATE TABLE `review` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `user_id` BIGINT NOT NULL COMMENT '评价用户ID',
  `merchant_id` BIGINT NOT NULL COMMENT '被评价商家ID',
  `order_id` BIGINT NOT NULL COMMENT '关联订单ID',
  `menu_item_id` BIGINT DEFAULT 0 COMMENT '关联菜品ID（0表示对商家整体评价）',
  `rating` TINYINT NOT NULL COMMENT '评分：1-5星',
  `content` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  `images` VARCHAR(1000) DEFAULT NULL COMMENT '评价图片URL，逗号分隔（最多3张）',
  `reply_content` VARCHAR(500) DEFAULT NULL COMMENT '商家回复内容',
  `reply_time` DATETIME DEFAULT NULL COMMENT '商家回复时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_merchant_id` (`merchant_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_menu_item_id` (`menu_item_id`),
  KEY `idx_rating` (`rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- ============================================
-- 八、骑手相关表
-- ============================================

-- 18. 骑手表
CREATE TABLE `rider` (
  `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法）',
  `user_id` BIGINT DEFAULT NULL COMMENT '关联用户ID（骑手也是平台用户）',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号码',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `id_card` VARCHAR(20) DEFAULT NULL COMMENT '身份证号',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `approval_status` TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核 1-已通过 2-已拒绝',
  `current_order_id` BIGINT DEFAULT 0 COMMENT '当前配送中的订单ID（0表示空闲）',
  `latitude` DECIMAL(10, 6) DEFAULT NULL COMMENT '当前位置纬度',
  `longitude` DECIMAL(10, 6) DEFAULT NULL COMMENT '当前位置经度',
  `total_delivered` INT DEFAULT 0 COMMENT '累计完成订单数',
  `rating` DECIMAL(3, 2) DEFAULT 5.00 COMMENT '骑手评分',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_approval_status` (`approval_status`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='骑手表';
