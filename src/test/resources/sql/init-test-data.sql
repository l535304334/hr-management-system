-- Ensure admin user exists (password is BCrypt hash of 'password')
INSERT IGNORE INTO sys_user (id, username, password, name, status, create_time, update_time)
VALUES (1, 'admin', '$2a$10$3vfP5hYc/Vh/nnec6uN1Qull5/xh6LiD85ZV6XmmG99Fgda9pKUoG', '管理员', 1, NOW(), NOW());

-- Ensure admin role exists (role_code must be 'ADMIN' to match PermissionInterceptor.ROLE_PERMISSION_MAP)
INSERT IGNORE INTO sys_role (id, role_code, role_name, create_time)
VALUES (1, 'ADMIN', '管理员', NOW());

-- Ensure user-role mapping exists
INSERT IGNORE INTO sys_user_role (id, user_id, role_id)
VALUES (1, 1, 1);

-- Ensure a test department exists
INSERT IGNORE INTO department (id, dept_name, parent_id, sort, create_time)
VALUES (1, '测试部门', 0, 1, NOW());
