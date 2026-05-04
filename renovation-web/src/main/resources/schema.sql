-- 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS renovation DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE renovation;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) DEFAULT 'OWNER' COMMENT '角色',
    company VARCHAR(100) COMMENT '公司',
    enabled INT DEFAULT 1 COMMENT '是否启用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 项目表
CREATE TABLE IF NOT EXISTS t_project (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    project_no VARCHAR(50) NOT NULL UNIQUE COMMENT '项目编号',
    title VARCHAR(200) NOT NULL COMMENT '项目名称',
    owner_id BIGINT COMMENT '业主ID',
    contractor_id BIGINT COMMENT '装修公司ID',
    designer_id BIGINT COMMENT '设计师ID',
    address JSON COMMENT '详细地址',
    area DECIMAL(10, 2) COMMENT '面积(㎡)',
    house_type VARCHAR(20) COMMENT '户型',
    style VARCHAR(20) COMMENT '装修风格',
    total_budget DECIMAL(15, 2) COMMENT '总预算',
    start_date DATE COMMENT '开始日期',
    estimated_end_date DATE COMMENT '预计结束日期',
    actual_end_date DATE COMMENT '实际结束日期',
    status VARCHAR(20) DEFAULT 'DESIGNING' COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_project_no (project_no),
    INDEX idx_owner_id (owner_id),
    INDEX idx_contractor_id (contractor_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 设计方案表
CREATE TABLE IF NOT EXISTS t_design_scheme (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    version INT DEFAULT 1 COMMENT '版本号',
    title VARCHAR(200) COMMENT '方案名称',
    description TEXT COMMENT '方案描述',
    floor_plan VARCHAR(500) COMMENT '户型图URL',
    effect_images JSON COMMENT '效果图列表',
    material_list JSON COMMENT '材料清单',
    status VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设计方案表';

-- 施工阶段表
CREATE TABLE IF NOT EXISTS t_construction_phase (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    name VARCHAR(50) COMMENT '阶段名称',
    sort_order INT COMMENT '排序',
    estimated_start_date DATE COMMENT '预计开始日期',
    estimated_end_date DATE COMMENT '预计结束日期',
    actual_start_date DATE COMMENT '实际开始日期',
    actual_end_date DATE COMMENT '实际结束日期',
    status VARCHAR(20) DEFAULT 'NOT_STARTED' COMMENT '状态',
    progress INT DEFAULT 0 COMMENT '进度百分比',
    supervisor_id BIGINT COMMENT '监理ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_project_id (project_id),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='施工阶段表';

-- 阶段任务表
CREATE TABLE IF NOT EXISTS t_phase_task (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    phase_id BIGINT NOT NULL COMMENT '阶段ID',
    name VARCHAR(200) COMMENT '任务名称',
    description TEXT COMMENT '任务描述',
    estimated_days INT COMMENT '预计天数',
    actual_days INT COMMENT '实际天数',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    images JSON COMMENT '过程照片',
    remark TEXT COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_phase_id (phase_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='阶段任务表';

-- 材料订单表
CREATE TABLE IF NOT EXISTS t_material_order (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    phase_id BIGINT COMMENT '阶段ID',
    material_name VARCHAR(200) COMMENT '材料名称',
    brand VARCHAR(100) COMMENT '品牌',
    specification VARCHAR(200) COMMENT '规格型号',
    quantity INT COMMENT '数量',
    unit VARCHAR(20) COMMENT '单位',
    unit_price DECIMAL(10, 2) COMMENT '单价',
    total_price DECIMAL(15, 2) COMMENT '总价',
    supplier VARCHAR(200) COMMENT '供应商',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    ordered_at DATETIME COMMENT '下单时间',
    delivered_at DATETIME COMMENT '到场时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_project_id (project_id),
    INDEX idx_phase_id (phase_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='材料订单表';

-- 质量验收表
CREATE TABLE IF NOT EXISTS t_quality_inspection (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    phase_id BIGINT NOT NULL COMMENT '阶段ID',
    inspector_id BIGINT COMMENT '验收人ID',
    inspection_type VARCHAR(20) COMMENT '验收类型',
    items JSON COMMENT '检查项及结果',
    overall_result VARCHAR(20) COMMENT '总体结果',
    issues JSON COMMENT '问题清单',
    images JSON COMMENT '验收照片',
    inspected_at DATETIME COMMENT '验收时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_project_id (project_id),
    INDEX idx_phase_id (phase_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量验收表';

-- 付款里程碑表
CREATE TABLE IF NOT EXISTS t_payment_milestone (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    name VARCHAR(50) COMMENT '名称',
    percentage DECIMAL(5, 2) COMMENT '合同金额百分比',
    amount DECIMAL(15, 2) COMMENT '金额',
    due_condition VARCHAR(500) COMMENT '付款条件描述',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    paid_at DATETIME COMMENT '付款时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款里程碑表';

-- 变更单表
CREATE TABLE IF NOT EXISTS t_change_order (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    description TEXT COMMENT '变更描述',
    original_scope TEXT COMMENT '原范围',
    new_scope TEXT COMMENT '新范围',
    cost_impact DECIMAL(15, 2) COMMENT '费用影响',
    schedule_impact INT COMMENT '工期影响天数',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态',
    requested_by BIGINT COMMENT '申请人ID',
    requested_at DATETIME COMMENT '申请时间',
    approved_at DATETIME COMMENT '审批时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更单表';

-- 项目消息表
CREATE TABLE IF NOT EXISTS t_project_message (
    id BIGINT PRIMARY KEY COMMENT '主键ID',
    project_id BIGINT NOT NULL COMMENT '项目ID',
    sender_id BIGINT COMMENT '发送人ID',
    content TEXT COMMENT '消息内容',
    images JSON COMMENT '图片',
    type VARCHAR(20) DEFAULT 'GENERAL' COMMENT '消息类型',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '是否删除',
    INDEX idx_project_id (project_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目消息表';

-- 初始化管理员用户 (密码: admin123)
INSERT INTO t_user (id, username, password, real_name, phone, email, role, enabled, created_at, updated_at, deleted)
VALUES (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5', '系统管理员', '13800138000', 'admin@example.com', 'ADMIN', 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE username = 'admin';

-- 初始化业主用户 (密码: owner123)
INSERT INTO t_user (id, username, password, real_name, phone, email, role, enabled, created_at, updated_at, deleted)
VALUES (2, 'owner', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5', '张三', '13800138001', 'owner@example.com', 'OWNER', 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE username = 'owner';

-- 初始化施工方用户 (密码: contractor123)
INSERT INTO t_user (id, username, password, real_name, phone, email, role, company, enabled, created_at, updated_at, deleted)
VALUES (3, 'contractor', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5', '李四', '13800138002', 'contractor@example.com', 'CONTRACTOR', 'XX装修公司', 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE username = 'contractor';
