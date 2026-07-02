CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    username VARCHAR(64) NOT NULL,
    password VARCHAR(255) NOT NULL,
    display_name VARCHAR(128) NOT NULL,
    phone VARCHAR(32),
    department_id BIGINT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    admin BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    code VARCHAR(64) NOT NULL,
    name VARCHAR(128) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_sys_role_code UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    parent_id BIGINT,
    title VARCHAR(128) NOT NULL,
    path VARCHAR(255),
    permission VARCHAR(128),
    type VARCHAR(32),
    sort_order INT NOT NULL DEFAULT 0,
    CONSTRAINT uk_sys_menu_permission UNIQUE (permission)
);

CREATE TABLE IF NOT EXISTS sys_department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    parent_id BIGINT,
    name VARCHAR(128),
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sys_data_scope (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    user_id BIGINT,
    role_id BIGINT,
    hotel_id BIGINT,
    building_id BIGINT,
    floor_id BIGINT
);

CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    CONSTRAINT uk_sys_user_role UNIQUE (user_id, role_id)
);

CREATE TABLE IF NOT EXISTS sys_role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    CONSTRAINT uk_sys_role_menu UNIQUE (role_id, menu_id)
);

CREATE TABLE IF NOT EXISTS sys_audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    type VARCHAR(64),
    actor_id BIGINT,
    actor_username VARCHAR(128),
    target VARCHAR(255),
    detail VARCHAR(1000),
    success BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS hotel (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    name VARCHAR(128) NOT NULL,
    address VARCHAR(255),
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS hotel_building (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    hotel_id BIGINT,
    name VARCHAR(128),
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS hotel_floor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    hotel_id BIGINT,
    building_id BIGINT,
    name VARCHAR(128),
    floor_no INT NOT NULL DEFAULT 0,
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS hotel_room_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    hotel_id BIGINT,
    name VARCHAR(128),
    capacity INT NOT NULL DEFAULT 0,
    remark VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS hotel_room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    hotel_id BIGINT,
    building_id BIGINT,
    floor_id BIGINT,
    room_type_id BIGINT,
    room_no VARCHAR(64) NOT NULL,
    status VARCHAR(64) NOT NULL,
    remark VARCHAR(255),
    CONSTRAINT uk_hotel_room_floor_room_no UNIQUE (floor_id, room_no)
);

CREATE TABLE IF NOT EXISTS hotel_check_in (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    room_id BIGINT,
    hotel_id BIGINT,
    building_id BIGINT,
    floor_id BIGINT,
    guest_name VARCHAR(128),
    phone VARCHAR(32),
    certificate_no VARCHAR(64),
    check_in_time TIMESTAMP(6) NULL,
    expected_checkout_time TIMESTAMP(6) NULL,
    actual_checkout_time TIMESTAMP(6) NULL,
    status VARCHAR(64) NOT NULL,
    remark VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS hotel_room_operation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    room_id BIGINT,
    hotel_id BIGINT,
    building_id BIGINT,
    floor_id BIGINT,
    operation_type VARCHAR(64),
    old_status VARCHAR(64),
    new_status VARCHAR(64),
    actor_id BIGINT,
    actor_username VARCHAR(128),
    source_client VARCHAR(64),
    remark VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS file_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    original_name VARCHAR(255),
    storage_path VARCHAR(512),
    content_type VARCHAR(128),
    size_bytes BIGINT NOT NULL DEFAULT 0,
    actor_id BIGINT
);

CREATE TABLE IF NOT EXISTS import_export_job (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    created_at TIMESTAMP(6) NULL,
    updated_at TIMESTAMP(6) NULL,
    job_type VARCHAR(64),
    actor_id BIGINT,
    file_name VARCHAR(255),
    status VARCHAR(64) NOT NULL,
    success_count INT NOT NULL DEFAULT 0,
    failure_count INT NOT NULL DEFAULT 0,
    result_file_path VARCHAR(512),
    error_details TEXT
);

CREATE INDEX idx_sys_data_scope_user_id ON sys_data_scope (user_id);
CREATE INDEX idx_sys_data_scope_role_id ON sys_data_scope (role_id);
CREATE INDEX idx_sys_audit_log_actor_id ON sys_audit_log (actor_id);
CREATE INDEX idx_hotel_building_hotel_id ON hotel_building (hotel_id);
CREATE INDEX idx_hotel_floor_building_id ON hotel_floor (building_id);
CREATE INDEX idx_hotel_room_floor_id ON hotel_room (floor_id);
CREATE INDEX idx_hotel_check_in_room_status ON hotel_check_in (room_id, status);
CREATE INDEX idx_hotel_check_in_floor_id ON hotel_check_in (floor_id);
CREATE INDEX idx_hotel_room_operation_room_created_at ON hotel_room_operation (room_id, created_at);
CREATE INDEX idx_hotel_room_operation_floor_id ON hotel_room_operation (floor_id);
