-- 人力资源管理系统数据库建表脚本（MySQL 8.0）
-- 说明：根据 entity/ 与 mapper/*.xml 整理，未在原开发库执行验证；
--       首次部署请按本文件顺序执行，并根据实际需要调整字段长度与索引。
-- 演示账号与测试数据见 src/test/resources/sql/init-test-data.sql。

CREATE DATABASE IF NOT EXISTS hr_management_system
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE hr_management_system;

CREATE TABLE IF NOT EXISTS sys_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)  NOT NULL COMMENT '登录名',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
  name        VARCHAR(50)  DEFAULT NULL COMMENT '姓名',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  status      TINYINT      DEFAULT 1 COMMENT '1 启用 0 禁用',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

CREATE TABLE IF NOT EXISTS sys_role (
  id          BIGINT      NOT NULL AUTO_INCREMENT,
  role_name   VARCHAR(50) NOT NULL COMMENT '角色名',
  role_code   VARCHAR(50) NOT NULL COMMENT '角色编码',
  description VARCHAR(255) DEFAULT NULL,
  create_time DATETIME    DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色';

CREATE TABLE IF NOT EXISTS sys_user_role (
  id      BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_role (user_id, role_id),
  KEY idx_user_role_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联';

CREATE TABLE IF NOT EXISTS department (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  dept_name   VARCHAR(100) NOT NULL COMMENT '部门名',
  parent_id   BIGINT       DEFAULT 0 COMMENT '父部门',
  manager_id  BIGINT       DEFAULT NULL COMMENT '负责人',
  phone       VARCHAR(20)  DEFAULT NULL,
  address     VARCHAR(255) DEFAULT NULL,
  sort        INT          DEFAULT 0,
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_department_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门';

CREATE TABLE IF NOT EXISTS employee (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  emp_no      VARCHAR(30)  NOT NULL COMMENT '工号',
  name        VARCHAR(50)  NOT NULL COMMENT '姓名',
  gender      VARCHAR(10)  DEFAULT NULL,
  birthday    DATE         DEFAULT NULL,
  id_card     VARCHAR(20)  DEFAULT NULL,
  phone       VARCHAR(20)  DEFAULT NULL,
  email       VARCHAR(100) DEFAULT NULL,
  address     VARCHAR(255) DEFAULT NULL,
  dept_id     BIGINT       DEFAULT NULL,
  position    VARCHAR(50)  DEFAULT NULL,
  entry_date  DATE         DEFAULT NULL,
  leave_date  DATE         DEFAULT NULL,
  status      TINYINT      DEFAULT 1 COMMENT '1 在职 0 离职',
  user_id     BIGINT       DEFAULT NULL COMMENT '绑定账号',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_employee_emp_no (emp_no),
  KEY idx_employee_dept (dept_id),
  KEY idx_employee_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工';

CREATE TABLE IF NOT EXISTS contract (
  id            BIGINT      NOT NULL AUTO_INCREMENT,
  emp_id        BIGINT      NOT NULL,
  contract_no   VARCHAR(50) NOT NULL,
  contract_type VARCHAR(50) DEFAULT NULL,
  start_date    DATE        DEFAULT NULL,
  end_date      DATE        DEFAULT NULL,
  status        TINYINT     DEFAULT 1,
  create_time   DATETIME    DEFAULT CURRENT_TIMESTAMP,
  update_time   DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_contract_no (contract_no),
  KEY idx_contract_emp (emp_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同';

CREATE TABLE IF NOT EXISTS attendance (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  emp_id         BIGINT       NOT NULL,
  attend_date    DATE         NOT NULL,
  check_in_time  DATETIME     DEFAULT NULL,
  check_out_time DATETIME     DEFAULT NULL,
  status         TINYINT      DEFAULT 0,
  remark         VARCHAR(255) DEFAULT NULL,
  create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_attendance_emp_date (emp_id, attend_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤';

CREATE TABLE IF NOT EXISTS leave_application (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  emp_id         BIGINT       NOT NULL,
  leave_type     TINYINT      DEFAULT NULL,
  start_date     DATE         DEFAULT NULL,
  end_date       DATE         DEFAULT NULL,
  days           INT          DEFAULT NULL,
  reason         VARCHAR(500) DEFAULT NULL,
  status         TINYINT      DEFAULT 0,
  approver_id    BIGINT       DEFAULT NULL,
  approve_time   DATETIME     DEFAULT NULL,
  approve_remark VARCHAR(255) DEFAULT NULL,
  create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP,
  update_time    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_leave_emp (emp_id),
  KEY idx_leave_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请';

CREATE TABLE IF NOT EXISTS salary (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  emp_id        BIGINT        NOT NULL,
  salary_month  VARCHAR(7)    NOT NULL COMMENT 'yyyy-MM',
  basic_salary  DECIMAL(12,2) DEFAULT 0.00,
  bonus         DECIMAL(12,2) DEFAULT 0.00,
  deduction     DECIMAL(12,2) DEFAULT 0.00,
  net_salary    DECIMAL(12,2) DEFAULT 0.00,
  pay_time      DATE          DEFAULT NULL,
  remark        VARCHAR(255)  DEFAULT NULL,
  create_time   DATETIME      DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_salary_emp_month (emp_id, salary_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='薪资';

CREATE TABLE IF NOT EXISTS operation_log (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  operation_type  VARCHAR(50)  DEFAULT NULL,
  module          VARCHAR(50)  DEFAULT NULL,
  description     VARCHAR(500) DEFAULT NULL,
  username        VARCHAR(50)  DEFAULT NULL,
  operation_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
  request_path    VARCHAR(255) DEFAULT NULL,
  request_method  VARCHAR(10)  DEFAULT NULL,
  request_params  TEXT,
  result          VARCHAR(50)  DEFAULT NULL,
  error_message   TEXT,
  client_ip       VARCHAR(50)  DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_log_time (operation_time),
  KEY idx_log_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

CREATE TABLE IF NOT EXISTS bind_request (
  id           BIGINT   NOT NULL AUTO_INCREMENT,
  employee_id  BIGINT   NOT NULL,
  user_id      BIGINT   NOT NULL,
  status       TINYINT  DEFAULT 0,
  create_time  DATETIME DEFAULT CURRENT_TIMESTAMP,
  approve_time DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_bind_employee (employee_id),
  KEY idx_bind_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工账号绑定申请';
