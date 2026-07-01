-- ============================================
-- 在线餐饮店铺平台 - 示例数据脚本
-- 版本: V1.0
-- 日期: 2026-06-29
-- 说明: 仅包含 INSERT 语句，供单独导入示例数据使用
-- ============================================

USE online_restaurant;

-- ============================================
-- 一、系统角色和权限
-- ============================================

-- 插入系统角色
INSERT INTO `system_role` (`id`, `role_name`, `role_code`, `description`, `status`) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '拥有平台所有权限', 1),
(2, '商家审核员', 'MERCHANT_REVIEWER', '负责商家入驻审核', 1),
(3, '客服', 'CUSTOMER_SERVICE', '负责处理用户咨询和投诉', 1),
(4, '运营管理员', 'OPERATOR', '负责平台运营管理', 1);

-- 插入系统权限（菜单层级）
INSERT INTO `system_permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `type`, `path`, `sort_order`, `icon`, `status`) VALUES
-- 一级菜单
(1, 0, '系统管理', 'system', 1, '/system', 100, 'el-icon-setting', 1),
(2, 0, '用户管理', 'user', 1, '/user', 90, 'el-icon-user', 1),
(3, 0, '商家管理', 'merchant', 1, '/merchant', 80, 'el-icon-shop', 1),
(4, 0, '菜品管理', 'menu', 1, '/menu', 70, 'el-icon-food', 1),
(5, 0, '订单管理', 'order', 1, '/order', 60, 'el-icon-shopping-cart', 1),
(6, 0, '骑手管理', 'rider', 1, '/rider', 50, 'el-icon-suitcase', 1),
(7, 0, '营销管理', 'marketing', 1, '/marketing', 40, 'el-icon-gift', 1),
(8, 0, '数据统计', 'statistics', 1, '/statistics', 30, 'el-icon-data-line', 1),
-- 系统管理子权限
(10, 1, '管理员列表', 'system:user:list', 2, '/system/user', 1, '', 1),
(11, 1, '新增管理员', 'system:user:add', 2, NULL, 2, '', 1),
(12, 1, '编辑管理员', 'system:user:edit', 2, NULL, 3, '', 1),
(13, 1, '删除管理员', 'system:user:delete', 2, NULL, 4, '', 1),
(14, 1, '角色列表', 'system:role:list', 2, '/system/role', 5, '', 1),
(15, 1, '权限列表', 'system:permission:list', 2, '/system/permission', 6, '', 1),
-- 用户管理子权限
(20, 2, '用户列表', 'user:list', 2, '/user/list', 1, '', 1),
(21, 2, '用户详情', 'user:detail', 2, '/user/detail/:id', 2, '', 1),
(22, 2, '禁用用户', 'user:disable', 2, NULL, 3, '', 1),
-- 商家管理子权限
(30, 3, '商家列表', 'merchant:list', 2, '/merchant/list', 1, '', 1),
(31, 3, '商家审核', 'merchant:audit', 2, '/merchant/audit', 2, '', 1),
(32, 3, '商家详情', 'merchant:detail', 2, '/merchant/detail/:id', 3, '', 1),
-- 菜品管理子权限
(40, 4, '菜品列表', 'menu:list', 2, '/menu/list', 1, '', 1),
(41, 4, '分类管理', 'menu:category', 2, '/menu/category', 2, '', 1),
-- 订单管理子权限
(50, 5, '订单列表', 'order:list', 2, '/order/list', 1, '', 1),
(51, 5, '订单详情', 'order:detail', 2, '/order/detail/:id', 2, '', 1),
(52, 5, '订单退款', 'order:refund', 2, NULL, 3, '', 1),
-- 骑手管理子权限
(60, 6, '骑手列表', 'rider:list', 2, '/rider/list', 1, '', 1),
(61, 6, '骑手审核', 'rider:audit', 2, '/rider/audit', 2, '', 1),
-- 营销管理子权限
(70, 7, '优惠券列表', 'coupon:list', 2, '/coupon/list', 1, '', 1),
(71, 7, '发放优惠券', 'coupon:issue', 2, NULL, 2, '', 1),
(72, 7, '评价管理', 'review:manage', 2, '/review/list', 3, '', 1);

-- 将超级管理员角色与所有权限关联（通过给超级管理员roleId=1实现）

-- ============================================
-- 二、系统管理员
-- ============================================

-- 插入超级管理员（密码: admin123）
INSERT INTO `system_user` (`id`, `username`, `password`, `real_name`, `phone`, `role_id`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', '13800000001', 1, 1);

-- ============================================
-- 三、系统配置
-- ============================================

INSERT INTO `sys_config` (`id`, `config_key`, `config_value`, `description`, `status`) VALUES
(1, 'platform_commission_rate', '0.15', '平台抽成比例（15%）', 1),
(2, 'max_order_distance', '5.00', '最大配送距离（公里）', 1),
(3, 'order_timeout_minutes', '30', '订单超时时间（分钟）', 1),
(4, 'rider_tip_min', '2.00', '骑手最低小费（元）', 1),
(5, 'user_register_points', '100', '新用户注册赠送积分', 1),
(6, 'review_points_reward', '10', '评价奖励积分', 1),
(7, 'system_name', '在线餐饮店铺平台', '系统名称', 1),
(8, 'system_version', 'V1.0.0', '系统版本号', 1);

-- ============================================
-- 四、用户（顾客端）
-- ============================================

-- 插入测试用户（密码: 123456）
INSERT INTO `sys_user` (`id`, `phone`, `nickname`, `avatar`, `password`, `gender`, `email`, `status`, `points`) VALUES
(1, '13800138000', '张三', NULL, '$2a$10$YcEQbgiXK53TrZMojnNyTRJZWm3lvbvSRsDBNXQu95OWPqzpWfNKm', 1, 'zhangsan@example.com', 1, 100),
(2, '13800138001', '李四', NULL, '$2a$10$YcEQbgiXK53TrZMojnNyTRJZWm3lvbvSRsDBNXQu95OWPqzpWfNKm', 2, 'lisi@example.com', 1, 200),
(3, '13800138002', '王五', NULL, '$2a$10$YcEQbgiXK53TrZMojnNyTRJZWm3lvbvSRsDBNXQu95OWPqzpWfNKm', 1, 'wangwu@example.com', 1, 50);

-- 插入测试用户的收货地址
INSERT INTO `delivery_address` (`id`, `user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`, `detail_address`, `latitude`, `longitude`, `is_default`) VALUES
(1, 1, '张三', '13800138000', '广东省', '深圳市', '南山区', '科技园南路88号腾讯大厦A座10楼', 22.542812, 113.941616, 1),
(2, 1, '张三', '13800138000', '广东省', '深圳市', '福田区', '福田CBD中心一路168号', 22.522555, 114.057564, 0),
(3, 2, '李四', '13800138001', '广东省', '深圳市', '罗湖区', '东门步行街解放路1008号', 22.543644, 114.119478, 1);

-- ============================================
-- 五、商家
-- ============================================

-- 插入示例商家1：老北京烤鸭店
INSERT INTO `merchant` (`id`, `name`, `logo`, `description`, `phone`, `address`, `latitude`, `longitude`, `delivery_radius`, `delivery_fee`, `min_order_amount`, `average_rating`, `total_sales`, `business_status`, `business_hours_start`, `business_hours_end`, `approval_status`) VALUES
(1, '老北京烤鸭店', NULL, '正宗北京烤鸭，传承百年工艺，选用优质填鸭，果木炭火烤制，皮脆肉嫩，入口即化。同时提供各类经典京菜和特色小吃。', '010-88888888', '北京市朝阳区建国路88号SOHO现代城A座1层', 39.908950, 116.498980, 5.00, 5.00, 20.00, 4.80, 12580, 1, '10:00', '22:00', 1);

-- 插入示例商家2：川味小馆
INSERT INTO `merchant` (`id`, `name`, `logo`, `description`, `phone`, `address`, `latitude`, `longitude`, `delivery_radius`, `delivery_fee`, `min_order_amount`, `average_rating`, `total_sales`, `business_status`, `business_hours_start`, `business_hours_end`, `approval_status`) VALUES
(2, '川味小馆', NULL, '地道四川风味，麻辣鲜香，精选上等花椒和朝天椒，每一道菜都经过厨师精心烹制。麻婆豆腐、水煮鱼、宫保鸡丁都是招牌必点！', '028-66666666', '成都市锦江区春熙路步行街268号', 30.657200, 104.079300, 3.00, 3.00, 15.00, 4.70, 8960, 1, '11:00', '21:30', 1);

-- 插入示例商家3：日式拉面屋
INSERT INTO `merchant` (`id`, `name`, `logo`, `description`, `phone`, `address`, `latitude`, `longitude`, `delivery_radius`, `delivery_fee`, `min_order_amount`, `average_rating`, `total_sales`, `business_status`, `business_hours_start`, `business_hours_end`, `approval_status`) VALUES
(3, '日式拉面屋', NULL, '来自日本东京的拉面师傅亲自主理，采用24小时熬制的豚骨高汤，手工拉制面条，口感劲道爽滑。', '0755-77777777', '深圳市南山区海岸城商业中心B1层', 22.523500, 113.935200, 4.00, 4.00, 25.00, 4.90, 5620, 1, '11:00', '21:00', 1);

-- ============================================
-- 六、菜品分类
-- ============================================

-- 老北京烤鸭店分类
INSERT INTO `menu_category` (`id`, `merchant_id`, `name`, `sort_order`) VALUES
(1, 1, '招牌烤鸭', 1),
(2, 1, '经典京菜', 2),
(3, 1, '特色小吃', 3),
(4, 1, '汤品饮料', 4);

-- 川味小馆分类
INSERT INTO `menu_category` (`id`, `merchant_id`, `name`, `sort_order`) VALUES
(5, 2, '麻辣热菜', 1),
(6, 2, '招牌川菜', 2),
(7, 2, '凉拌小菜', 3),
(8, 2, '米饭主食', 4);

-- 日式拉面屋分类
INSERT INTO `menu_category` (`id`, `merchant_id`, `name`, `sort_order`) VALUES
(9, 3, '经典拉面', 1),
(10, 3, '日式料理', 2),
(11, 3, '小食饮品', 3);

-- ============================================
-- 七、菜品
-- ============================================

-- 老北京烤鸭店菜品
INSERT INTO `menu_item` (`id`, `merchant_id`, `category_id`, `name`, `description`, `image`, `price`, `original_price`, `sales`, `rating`, `stock`, `tags`, `is_recommended`, `status`) VALUES
(1, 1, 1, '北京烤鸭（整只）', '选用优质填鸭，果木炭火烤制，配荷叶饼、甜面酱、葱丝黄瓜条', NULL, 268.00, 328.00, 3560, 4.9, -1, '招牌,热销,果木炭烤', 1, 1),
(2, 1, 1, '烤鸭半只', '半只北京烤鸭，适合1-2人食用，配荷叶饼和酱料', NULL, 158.00, 188.00, 2890, 4.8, -1, '招牌,热销', 1, 1),
(3, 1, 1, '鸭架汤', '烤鸭剩下的鸭架熬制的浓汤，鲜美暖胃', NULL, 38.00, NULL, 1200, 4.7, -1, '汤品,暖心', 0, 1),
(4, 1, 2, '宫保鸡丁', '经典川菜式做法，鸡胸肉配花生米，甜辣可口', NULL, 32.00, NULL, 2100, 4.6, -1, '下饭菜,经典', 0, 1),
(5, 1, 2, '北京炸酱面', '手工面条配自制黄酱炸酱，菜码丰富', NULL, 28.00, 35.00, 1800, 4.7, -1, '面食,手工', 1, 1),
(6, 1, 2, '糖醋里脊', '外酥里嫩的猪里脊裹上酸甜糖醋汁', NULL, 38.00, NULL, 960, 4.5, -1, '酸甜,经典', 0, 1),
(7, 1, 3, '驴打滚', '传统北京小吃，糯米粉裹豆沙和黄豆面', NULL, 18.00, NULL, 680, 4.6, -1, '甜品,传统小吃', 0, 1),
(8, 1, 3, '豌豆黄', '老北京传统点心，细腻香甜', NULL, 15.00, NULL, 520, 4.5, -1, '甜品,传统', 0, 1),
(9, 1, 4, '酸梅汤', '古法熬制酸梅汤，解腻消暑', NULL, 12.00, NULL, 3200, 4.8, -1, '饮品,解腻,热销', 1, 1),
(10, 1, 4, '豆浆', '现磨醇香豆浆，可冷热', NULL, 8.00, NULL, 1500, 4.5, -1, '饮品,早餐', 0, 1);

-- 川味小馆菜品
INSERT INTO `menu_item` (`id`, `merchant_id`, `category_id`, `name`, `description`, `image`, `price`, `original_price`, `sales`, `rating`, `stock`, `tags`, `is_recommended`, `status`) VALUES
(11, 2, 5, '麻婆豆腐', '正宗川味麻婆豆腐，麻辣鲜香嫩爽，豆瓣酱和花椒的完美组合', NULL, 22.00, NULL, 4200, 4.8, -1, '招牌,麻辣,下饭', 1, 1),
(12, 2, 5, '水煮鱼', '鲜嫩鱼片配豆芽，滚烫红油浇淋，麻辣过瘾', NULL, 58.00, 68.00, 2800, 4.9, -1, '招牌,麻辣,热销', 1, 1),
(13, 2, 5, '辣子鸡', '重庆辣子鸡，鸡肉外酥里嫩，在辣椒堆中找鸡块的乐趣', NULL, 38.00, NULL, 1900, 4.7, -1, '香辣,下酒菜', 0, 1),
(14, 2, 5, '回锅肉', '经典川菜，五花肉配蒜苗豆瓣酱爆炒', NULL, 32.00, NULL, 2400, 4.6, -1, '下饭菜,经典', 0, 1),
(15, 2, 6, '宫保虾球', '大虾配花生米，甜辣微麻，口感丰富', NULL, 48.00, 58.00, 1100, 4.7, -1, '招牌,海鲜', 1, 1),
(16, 2, 6, '夫妻肺片', '经典川味凉菜，牛杂切片配红油辣椒', NULL, 28.00, NULL, 1600, 4.6, -1, '凉菜,经典', 0, 1),
(17, 2, 7, '凉拌黄瓜', '清爽开胃凉菜，蒜泥醋汁', NULL, 12.00, NULL, 3500, 4.5, -1, '凉菜,清爽', 0, 1),
(18, 2, 7, '口水鸡', '麻辣鲜香的冷吃鸡菜', NULL, 32.00, 38.00, 1400, 4.7, -1, '凉菜,招牌', 1, 1),
(19, 2, 8, '四川担担面', '传统川味面食，肉臊花生碎淋上红油', NULL, 18.00, NULL, 2200, 4.6, -1, '面食,麻辣', 0, 1),
(20, 2, 8, '蛋炒饭', '粒粒分明的川式蛋炒饭', NULL, 12.00, NULL, 2800, 4.5, -1, '主食,简单', 0, 1);

-- 日式拉面屋菜品
INSERT INTO `menu_item` (`id`, `merchant_id`, `category_id`, `name`, `description`, `image`, `price`, `original_price`, `sales`, `rating`, `stock`, `tags`, `is_recommended`, `status`) VALUES
(21, 3, 9, '经典豚骨拉面', '24小时熬制豚骨高汤，配叉烧溏心蛋海苔，浓郁醇厚', NULL, 42.00, NULL, 3200, 4.9, -1, '招牌,热销,豚骨', 1, 1),
(22, 3, 9, '味噌拉面', '北海道味噌风味，配玉米黄油，温暖浓郁', NULL, 38.00, NULL, 1800, 4.8, -1, '味噌,暖胃', 0, 1),
(23, 3, 9, '酱油拉面', '清淡酱油底汤，适合不喜欢太重口味的顾客', NULL, 35.00, 42.00, 1200, 4.7, -1, '清淡,经典', 0, 1),
(24, 3, 9, '辛辣味噌拉面', '重口味味噌加辣椒油，冬天暖身首选', NULL, 40.00, NULL, 900, 4.6, -1, '辣,味噌', 0, 1),
(25, 3, 10, '日式煎饺', '外皮酥脆内馅多汁的手工煎饺', NULL, 18.00, NULL, 2600, 4.7, -1, '小吃,煎饺', 1, 1),
(26, 3, 10, '照烧鸡排饭', '日式照烧汁腌制鸡排配米饭', NULL, 32.00, NULL, 1500, 4.6, -1, '饭类,照烧', 0, 1),
(27, 3, 10, '章鱼小丸子', '日式经典小吃，外酥内软', NULL, 22.00, NULL, 1100, 4.5, -1, '小吃,日式', 0, 1),
(28, 3, 11, '抹茶冰淇淋', '宇治抹茶制成的冰淇淋，茶香浓郁', NULL, 15.00, NULL, 2000, 4.8, -1, '甜品,抹茶', 1, 1),
(29, 3, 11, '乌龙茶', '日式焙煎乌龙茶，清爽解腻', NULL, 8.00, NULL, 3000, 4.5, -1, '饮品,茶', 0, 1),
(30, 3, 11, '日式柠檬苏打', '气泡水配新鲜柠檬，夏日清凉', NULL, 12.00, NULL, 1400, 4.6, -1, '饮品,气泡水', 0, 1);

-- ============================================
-- 八、菜品规格
-- ============================================

-- 北京烤鸭规格
INSERT INTO `menu_item_spec` (`id`, `menu_item_id`, `spec_name`, `spec_value`, `price_adjustment`, `stock`, `sort_order`) VALUES
(1, 1, '规格', '整只烤鸭（4-6人）', 0.00, -1, 1),
(2, 1, '规格', '半只烤鸭（1-2人）', -110.00, -1, 2),
(3, 2, '规格', '半只烤鸭（1-2人）', 0.00, -1, 1),
(4, 5, '面条规格', '标准份', 0.00, -1, 1),
(5, 5, '面条规格', '加量份', 5.00, -1, 2);

-- 川味小馆规格
INSERT INTO `menu_item_spec` (`id`, `menu_item_id`, `spec_name`, `spec_value`, `price_adjustment`, `stock`, `sort_order`) VALUES
(6, 11, '辣度', '微辣', 0.00, -1, 1),
(7, 11, '辣度', '中辣', 0.00, -1, 2),
(8, 11, '辣度', '特辣', 0.00, -1, 3),
(9, 12, '分量', '标准份（1-2人）', 0.00, -1, 1),
(10, 12, '分量', '大份（3-4人）', 20.00, -1, 2),
(11, 13, '辣度', '微辣', 0.00, -1, 1),
(12, 13, '辣度', '中辣', 0.00, -1, 2),
(13, 13, '辣度', '特辣', 0.00, -1, 3);

-- 日式拉面屋规格
INSERT INTO `menu_item_spec` (`id`, `menu_item_id`, `spec_name`, `spec_value`, `price_adjustment`, `stock`, `sort_order`) VALUES
(14, 21, '面条硬度', '软面', 0.00, -1, 1),
(15, 21, '面条硬度', '标准', 0.00, -1, 2),
(16, 21, '面条硬度', '硬面', 0.00, -1, 3),
(17, 21, '加料', '加叉烧', 10.00, -1, 4),
(18, 21, '加料', '加溏心蛋', 5.00, -1, 5),
(19, 25, '数量', '4个装', 0.00, -1, 1),
(20, 25, '数量', '6个装', 8.00, -1, 2);

-- ============================================
-- 九、优惠券
-- ============================================

-- 全场通用优惠券
INSERT INTO `coupon` (`id`, `name`, `type`, `discount_value`, `min_amount`, `total_count`, `issued_count`, `valid_from`, `valid_to`, `merchant_id`) VALUES
(1, '新用户专享满50减10', 1, 10.00, 50.00, 10000, 0, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 0),
(2, '周末狂欢满30减5', 1, 5.00, 30.00, 50000, 0, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 0),
(3, '全场8折优惠券', 2, 0.80, 0.00, 5000, 0, '2026-07-01 00:00:00', '2026-07-07 23:59:59', 0),
(4, '无门槛5元代金券', 3, 5.00, 0.00, 20000, 0, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 0);

-- 老北京烤鸭店专属优惠券
INSERT INTO `coupon` (`id`, `name`, `type`, `discount_value`, `min_amount`, `total_count`, `issued_count`, `valid_from`, `valid_to`, `merchant_id`) VALUES
(5, '烤鸭店满100减20', 1, 20.00, 100.00, 3000, 0, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 1),
(6, '烤鸭店新人首单立减15', 3, 15.00, 0.00, 2000, 0, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1);

-- 川味小馆专属优惠券
INSERT INTO `coupon` (`id`, `name`, `type`, `discount_value`, `min_amount`, `total_count`, `issued_count`, `valid_from`, `valid_to`, `merchant_id`) VALUES
(7, '川味小馆满60减12', 1, 12.00, 60.00, 3000, 0, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 2),
(8, '川味小馆满40减8', 1, 8.00, 40.00, 5000, 0, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 2);

-- 日式拉面屋专属优惠券
INSERT INTO `coupon` (`id`, `name`, `type`, `discount_value`, `min_amount`, `total_count`, `issued_count`, `valid_from`, `valid_to`, `merchant_id`) VALUES
(9, '拉面屋满50减10', 1, 10.00, 50.00, 2000, 0, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 3),
(10, '拉面屋无门槛3元代金券', 3, 3.00, 0.00, 5000, 0, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 3);

-- ============================================
-- 十、用户优惠券
-- ============================================

-- 给用户1发放一些优惠券
INSERT INTO `user_coupon` (`id`, `user_id`, `coupon_id`, `status`, `order_id`, `used_time`, `expire_time`) VALUES
(1, 1, 1, 0, NULL, NULL, '2026-12-31 23:59:59'),
(2, 1, 4, 0, NULL, NULL, '2026-12-31 23:59:59'),
(3, 1, 5, 1, 100, '2026-06-15 12:30:00', '2026-12-31 23:59:59'),
(4, 2, 2, 0, NULL, NULL, '2026-12-31 23:59:59'),
(5, 2, 7, 0, NULL, NULL, '2026-12-31 23:59:59'),
(6, 3, 3, 2, 105, '2026-06-20 18:00:00', '2026-07-07 23:59:59');

-- ============================================
-- 十一、订单（示例）
-- ============================================

-- 示例订单1：用户在老北京烤鸭店的订单
INSERT INTO `orders` (`id`, `order_no`, `user_id`, `merchant_id`, `rider_id`, `total_amount`, `delivery_fee`, `discount_amount`, `actual_amount`, `payment_method`, `payment_time`, `order_status`, `cancel_reason`, `delivery_address`, `receiver_name`, `receiver_phone`, `remark`, `estimated_delivery_time`, `actual_delivery_time`) VALUES
(1, 'ORD2026062800000001', 1, 1, 10, 296.00, 5.00, 20.00, 281.00, 'wechat', '2026-06-28 12:00:30', 5, NULL, '广东省深圳市南山区科技园南路88号腾讯大厦A座10楼', '张三', '13800138000', '多加酱', '2026-06-28 12:30:00', '2026-06-28 12:25:00');

-- 示例订单2：用户在川味小馆的订单
INSERT INTO `orders` (`id`, `order_no`, `user_id`, `merchant_id`, `rider_id`, `total_amount`, `delivery_fee`, `discount_amount`, `actual_amount`, `payment_method`, `payment_time`, `order_status`, `cancel_reason`, `delivery_address`, `receiver_name`, `receiver_phone`, `remark`, `estimated_delivery_time`, `actual_delivery_time`) VALUES
(2, 'ORD2026062800000002', 2, 2, 10, 90.00, 3.00, 5.00, 88.00, 'balance', '2026-06-28 18:30:15', 5, NULL, '广东省深圳市罗湖区东门步行街解放路1008号', '李四', '13800138001', '微辣不要葱', '2026-06-28 19:00:00', '2026-06-28 18:55:00');

-- 示例订单3：待配送订单
INSERT INTO `orders` (`id`, `order_no`, `user_id`, `merchant_id`, `rider_id`, `total_amount`, `delivery_fee`, `discount_amount`, `actual_amount`, `payment_method`, `payment_time`, `order_status`, `cancel_reason`, `delivery_address`, `receiver_name`, `receiver_phone`, `remark`, `estimated_delivery_time`, `actual_delivery_time`) VALUES
(3, 'ORD2026062800000003', 1, 3, 11, 42.00, 4.00, 0.00, 46.00, 'alipay', '2026-06-28 19:00:00', 4, NULL, '广东省深圳市南山区海岸城商业中心B1层', '张三', '13800138000', '', '2026-06-28 19:30:00', NULL);

-- 示例订单4：已取消订单
INSERT INTO `orders` (`id`, `order_no`, `user_id`, `merchant_id`, `rider_id`, `total_amount`, `delivery_fee`, `discount_amount`, `actual_amount`, `payment_method`, `payment_time`, `order_status`, `cancel_reason`, `delivery_address`, `receiver_name`, `receiver_phone`, `remark`, `estimated_delivery_time`, `actual_delivery_time`) VALUES
(4, 'ORD2026062700000001', 3, 1, 0, 188.00, 5.00, 0.00, 193.00, 'wechat', '2026-06-27 12:15:00', 6, '用户主动取消', '广东省深圳市南山区科技园南路88号', '王五', '13800138002', '', NULL, NULL);

-- 订单明细
INSERT INTO `order_item` (`id`, `order_id`, `menu_item_id`, `menu_item_name`, `image`, `price`, `quantity`, `spec_ids`, `remark`) VALUES
(1, 1, 1, '北京烤鸭（整只）', NULL, 268.00, 1, '1', ''),
(2, 1, 9, '酸梅汤', NULL, 12.00, 2, '', ''),
(3, 1, 7, '驴打滚', NULL, 18.00, 1, '', ''),
(4, 2, 11, '麻婆豆腐', NULL, 22.00, 2, '6', '微辣'),
(5, 2, 12, '水煮鱼', NULL, 58.00, 1, '9', '标准份'),
(6, 2, 17, '凉拌黄瓜', NULL, 12.00, 1, '', ''),
(7, 3, 21, '经典豚骨拉面', NULL, 42.00, 1, '14,17', '软面+加叉烧');

-- ============================================
-- 十二、评价
-- ============================================

INSERT INTO `review` (`id`, `user_id`, `merchant_id`, `order_id`, `menu_item_id`, `rating`, `content`, `images`, `reply_content`, `reply_time`) VALUES
(1, 1, 1, 1, 0, 5, '烤鸭非常正宗，皮脆肉嫩，服务也很好，配送准时！会再来的。', NULL, '感谢您的好评，期待您的再次光临！', '2026-06-28 14:00:00'),
(2, 2, 2, 2, 11, 5, '麻婆豆腐太好吃啦，麻辣适中，米饭都能吃两碗！', NULL, '谢谢您的认可，我们会继续保持品质！', '2026-06-28 20:00:00'),
(3, 1, 3, 3, 21, 4, '拉面味道不错，汤头很浓郁，就是配送稍微慢了一点。', NULL, NULL, NULL);

-- ============================================
-- 十三、收藏
-- ============================================

INSERT INTO `favorite` (`id`, `user_id`, `merchant_id`, `menu_item_id`) VALUES
(1, 1, 1, 0),
(2, 1, 3, 0),
(3, 2, 2, 0),
(4, 2, 1, 1),
(5, 3, 3, 21);

-- ============================================
-- 十四、骑手
-- ============================================

INSERT INTO `rider` (`id`, `user_id`, `real_name`, `phone`, `avatar`, `id_card`, `status`, `approval_status`, `current_order_id`, `latitude`, `longitude`, `total_delivered`, `rating`) VALUES
(10, 4, '刘德华', '13900001001', NULL, '110101199001011001', 1, 1, 3, 22.542812, 113.941616, 328, 4.8),
(11, 5, '张学友', '13900001002', NULL, '110101199002021002', 1, 1, 0, 22.530000, 113.930000, 512, 4.9),
(12, 6, '郭富城', '13900001003', NULL, '110101199003031003', 1, 0, 0, NULL, NULL, 0, 0.00);
