-- 社区临时停车互助系统 - 数据库初始化脚本
-- MySQL 5.7+

-- 创建数据库
CREATE DATABASE IF NOT EXISTS parking_assist DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE parking_assist;

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 车辆表
DROP TABLE IF EXISTS vehicle;
CREATE TABLE vehicle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    plate_number VARCHAR(20) NOT NULL UNIQUE COMMENT '车牌号',
    car_type VARCHAR(50) COMMENT '车型',
    color VARCHAR(20) COMMENT '颜色',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_plate_number (plate_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 停车记录表
DROP TABLE IF EXISTS parking_record;
CREATE TABLE parking_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    parking_code VARCHAR(32) NOT NULL UNIQUE COMMENT '停车码',
    expected_duration INT COMMENT '预计停留时长(分钟)',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    parking_location VARCHAR(200) COMMENT '停车位置',
    start_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    is_active TINYINT(1) DEFAULT 1 COMMENT '是否有效 0-无效 1-有效',
    INDEX idx_user_id (user_id),
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_parking_code (parking_code),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车记录表';

-- 挪车请求表
DROP TABLE IF EXISTS move_car_request;
CREATE TABLE move_car_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    parking_record_id BIGINT NOT NULL COMMENT '停车记录ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    vehicle_owner_id BIGINT NOT NULL COMMENT '车主用户ID',
    requester_id BIGINT COMMENT '请求人用户ID（登录用户）',
    requester_phone VARCHAR(20) COMMENT '请求人电话（匿名用户）',
    request_location VARCHAR(200) COMMENT '请求位置',
    request_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '请求时间',
    response_status VARCHAR(30) DEFAULT 'PENDING' COMMENT '响应状态 PENDING-待响应 DEPARTED-已出发 ARRIVED-已到达 UNABLE-无法挪车',
    response_time DATETIME COMMENT '响应时间',
    response_remark VARCHAR(500) COMMENT '响应备注',
    INDEX idx_vehicle_owner_id (vehicle_owner_id),
    INDEX idx_requester_id (requester_id),
    INDEX idx_parking_record_id (parking_record_id),
    INDEX idx_response_status (response_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='挪车请求表';

-- 初始化测试数据
-- 密码都是 123456
-- INSERT INTO sys_user (phone, password, nickname) VALUES
-- ('13800138001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '张三'),
-- ('13800138002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '李四');
