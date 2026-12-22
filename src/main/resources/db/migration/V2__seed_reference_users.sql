-- Demo users: password is "password" for local/dev only.
INSERT INTO user_account (id, username, password_hash, display_name, role, manager_id) VALUES
  (1, 'alice', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Alice Employee', 'EMPLOYEE', 2),
  (2, 'bob', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Bob Manager', 'MANAGER', NULL),
  (3, 'carol', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'Carol HR', 'HR_ADMIN', NULL);

INSERT INTO leave_balance (id, user_id, leave_type, calendar_year, days_remaining) VALUES
  (1, 1, 'ANNUAL', 2025, 12.0),
  (2, 1, 'SICK', 2025, 5.0);