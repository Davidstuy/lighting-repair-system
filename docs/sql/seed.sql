SET NAMES utf8mb4;
USE lighting;

-- 账号密码统一 123456，散列=sha256("123456:"+手机号)
INSERT INTO user (id, phone, password, name, role, status) VALUES
(1, '13900000001', 'd8676bf1515b1e7daa639b5584b78d0c8c9cdf42535150b7f508027dcbe19b36', '系统管理员', 'admin', 1),
(11, '13900000011', 'd033f91713ddf9f80da1b073d2f04586de69d6a54b7167a6bc4eebab40ac3e8f', '张师傅', 'worker', 1),
(12, '13900000012', 'e9513778c61650f12d4efa7f1dfdc016e019bbb287f012077b713416e3122401', '李师傅', 'worker', 1),
(13, '13900000013', 'c185965bbc6d427d68fa65dc5233e7ce3da33942bb99aa0f135ec3e2443618dd', '王师傅', 'worker', 1),
(21, '13900000021', 'cb7bd05158c8e8c482a7b942058a16f062b1f73a95bb1f3bfe12d86e6e63dedb', '陈女士', 'customer', 1),
(22, '13900000022', '56bdabfffa199a838bb61fa472768cc25dc45c558ae308b6c056dff9e5cd67e9', '刘先生', 'customer', 1),
(23, '13900000023', '52e6416f1670cb4cf4b2ccf713c3c485284e705745cf87118f60d597442cc9d5', '赵先生', 'customer', 1);

INSERT INTO worker_profile (user_id, resident_address, lng, lat, on_duty, rating_avg, rating_count, total_orders, avg_response_minutes) VALUES
(11, '合肥市蜀山区政务区', 117.2790000, 31.8560000, 1, 4.80, 25, 60, 18),
(12, '合肥市庐阳区三孝口', 117.2560000, 31.8640000, 1, 4.50, 12, 30, 35),
(13, '合肥市包河区滨湖新区', 117.2990000, 31.7100000, 0, 4.90, 40, 88, 12);

INSERT INTO skill (id, name, sort) VALUES
(1, '普通灯具安装', 1),
(2, '吊灯/水晶灯安装', 2),
(3, '高空作业', 3),
(4, '线路故障维修', 4),
(5, '智能灯光调试', 5),
(6, '灯具清洗保养', 6);

INSERT INTO worker_skill (worker_id, skill_id) VALUES
(11, 1), (11, 2), (11, 3), (11, 4),
(12, 1), (12, 4),
(13, 1), (13, 2), (13, 3), (13, 5), (13, 6);

INSERT INTO service_type (id, name, visit_fee) VALUES
(1, '普通灯具安装', 30.00),
(2, '吊灯/水晶灯安装', 50.00),
(3, '灯具不亮维修', 30.00),
(4, '灯具闪烁维修', 30.00),
(5, '智能灯光改造', 60.00),
(6, '高空商业灯饰安装', 100.00);

INSERT INTO service_type_skill (service_type_id, skill_id) VALUES
(1, 1),
(2, 2), (2, 3),
(3, 4),
(4, 4),
(5, 5),
(6, 3), (6, 1);

INSERT INTO notice (title, content, status, publisher_id) VALUES
('系统上线公告', '灯饰安装维修服务平台正式上线，新用户首单上门费八折。', 1, 1),
('雨季用电安全提示', '雷雨天气请勿自行安装户外灯饰，报修可预约雨后再服务。', 1, 1);

INSERT INTO address (user_id, contact_name, contact_phone, detail, lng, lat, is_default) VALUES
(21, '陈女士', '13900000021', '合肥市蜀山区潜山路190号华润大厦A座1203', 117.2420000, 31.8510000, 1),
(22, '刘先生', '13900000022', '合肥市庐阳区蒙城北路与凤台路交口金域华府3栋1802', 117.2640000, 31.8830000, 1),
(23, '赵先生', '13900000023', '合肥市包河区徽州大道滨湖时光小区12栋601', 117.2950000, 31.7150000, 1);

INSERT INTO product_category (id, name, sort) VALUES
(1, '客厅主灯', 1),
(2, '卧室灯', 2),
(3, '商业工程灯', 3);

INSERT INTO product (category_id, name, model, price) VALUES
(1, '现代简约吸顶灯', 'XD-3201', 259.00),
(1, '轻奢水晶吊灯', 'SJ-8802', 1299.00),
(2, '北欧卧室吊灯', 'BE-1105', 189.00),
(3, 'LED模组投光灯', 'GF-200W', 340.00);

INSERT INTO part (id, name, spec, unit, stock, warn_threshold, cost_price, sale_price) VALUES
(1, 'LED驱动电源', '36W 恒流', '个', 50, 10, 18.00, 35.00),
(2, '遥控分段器', '三路', '个', 80, 15, 6.00, 15.00),
(3, '水晶灯挂钩', 'M8 加重', '套', 8, 10, 12.00, 25.00),
(4, '灯带', '2835 暖白 5米', '卷', 30, 5, 25.00, 45.00),
(5, '空气开关', '2P 32A', '个', 40, 8, 22.00, 40.00);
