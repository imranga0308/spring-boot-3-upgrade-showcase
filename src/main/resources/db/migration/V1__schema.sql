CREATE SEQUENCE user_account_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE leave_balance_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE leave_request_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE approval_step_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE audit_event_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE user_account (
    id              BIGINT PRIMARY KEY,
    username        VARCHAR(64) NOT NULL,
    password_hash   VARCHAR(128) NOT NULL,
    display_name    VARCHAR(128) NOT NULL,
    role            VARCHAR(32) NOT NULL,
    manager_id      BIGINT
);

CREATE TABLE leave_balance (
    id              BIGINT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    leave_type      VARCHAR(32) NOT NULL,
    calendar_year   INT NOT NULL,
    days_remaining  DECIMAL(6, 1) NOT NULL
);

CREATE TABLE leave_request (
    id              BIGINT PRIMARY KEY,
    employee_id     BIGINT NOT NULL,
    leave_type      VARCHAR(32) NOT NULL,
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    requested_days  DECIMAL(6, 1) NOT NULL,
    reason          VARCHAR(500),
    status          VARCHAR(32) NOT NULL,
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL
);

CREATE TABLE approval_step (
    id              BIGINT PRIMARY KEY,
    leave_request_id BIGINT NOT NULL,
    step_order      INT NOT NULL,
    approver_id     BIGINT NOT NULL,
    decision        VARCHAR(32) NOT NULL,
    comment         VARCHAR(500),
    decided_at      TIMESTAMP,
    CONSTRAINT fk_approval_leave FOREIGN KEY (leave_request_id) REFERENCES leave_request(id)
);

CREATE TABLE audit_event (
    id              BIGINT PRIMARY KEY,
    entity_type     VARCHAR(64) NOT NULL,
    entity_id       BIGINT NOT NULL,
    action          VARCHAR(64) NOT NULL,
    actor_id        BIGINT,
    detail          VARCHAR(2000) NOT NULL,
    occurred_at     TIMESTAMP NOT NULL
);

CREATE UNIQUE INDEX uk_user_account_username ON user_account(username);
CREATE UNIQUE INDEX uk_leave_balance_user_type_year ON leave_balance(user_id, leave_type, calendar_year);
CREATE INDEX idx_leave_request_employee ON leave_request(employee_id);
CREATE INDEX idx_leave_request_status ON leave_request(status);