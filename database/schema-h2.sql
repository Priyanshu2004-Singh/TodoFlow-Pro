-- H2-compatible schema derived from SQL Server schema.sql

DROP TABLE IF EXISTS activity_logs;
DROP TABLE IF EXISTS todos;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(120) NOT NULL,
    role_name VARCHAR(20) NOT NULL DEFAULT 'USER',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    remember_token VARCHAR(120),
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    role_name VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_roles_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    name VARCHAR(80) NOT NULL,
    description VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_categories_user_name UNIQUE (user_id, name),
    CONSTRAINT fk_categories_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE todos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category_id INT NULL,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(1000) NULL,
    priority VARCHAR(10) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    status VARCHAR(15) NOT NULL CHECK (status IN ('PENDING', 'COMPLETED')),
    due_date DATE NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_todos_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_todos_categories FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE INDEX idx_todos_user_status ON todos(user_id, status);
CREATE INDEX idx_todos_user_priority ON todos(user_id, priority);
CREATE INDEX idx_todos_due_date ON todos(due_date);

CREATE TABLE activity_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    action_type VARCHAR(50) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id INT NULL,
    details VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_activity_logs_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT INTO users (full_name, username, email, password_hash, role_name, active)
VALUES
('System Administrator', 'admin', 'admin@todoapp.local', '$2a$10$5/NFAi62MEnFdnvJqhRCTuNQsQwVh9RwGgX4u9ACGaok9Y41EYZTO', 'ADMIN', TRUE),
('Demo User', 'demo', 'demo@todoapp.local', '$2a$10$wDdSEDUXG3xG3azygV8jj.tmXPhAeGtwwJq3v1HxXROLzmJ0MyAVa', 'USER', TRUE);

INSERT INTO user_roles (user_id, role_name)
VALUES (1, 'ADMIN'), (2, 'USER');

INSERT INTO categories (user_id, name, description)
VALUES
(2, 'Work', 'Work related tasks'),
(2, 'Personal', 'Personal reminders'),
(1, 'Admin', 'Administration tasks');

INSERT INTO todos (user_id, category_id, title, description, priority, status, due_date)
VALUES
(2, 1, 'Prepare quarterly report', 'Compile KPIs and send to manager', 'HIGH', 'PENDING', DATEADD('DAY', 2, CURRENT_DATE)),
(2, 2, 'Buy groceries', 'Milk, bread, eggs, vegetables', 'MEDIUM', 'COMPLETED', DATEADD('DAY', -1, CURRENT_DATE)),
(2, 1, 'Review project backlog', 'Reorder stories for next sprint', 'LOW', 'PENDING', DATEADD('DAY', 5, CURRENT_DATE));

INSERT INTO activity_logs (user_id, action_type, entity_type, entity_id, details)
VALUES
(2, 'CREATE', 'TODO', 1, 'Seeded todo created'),
(2, 'COMPLETE', 'TODO', 2, 'Seeded todo marked complete');
