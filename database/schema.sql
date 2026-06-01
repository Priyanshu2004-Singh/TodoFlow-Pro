USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.sql_logins WHERE name = 'todoapp_user')
BEGIN
    CREATE LOGIN todoapp_user
    WITH PASSWORD = 'TodoApp@12345', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF;
END
GO

IF DB_ID('todo_management_db') IS NULL
BEGIN
    CREATE DATABASE todo_management_db;
END
GO

USE todo_management_db;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'todoapp_user')
BEGIN
    CREATE USER todoapp_user FOR LOGIN todoapp_user;
END
GO

IF IS_ROLEMEMBER('db_owner', 'todoapp_user') = 0
BEGIN
    ALTER ROLE db_owner ADD MEMBER todoapp_user;
END
GO

IF OBJECT_ID('activity_logs', 'U') IS NOT NULL DROP TABLE activity_logs;
IF OBJECT_ID('todos', 'U') IS NOT NULL DROP TABLE todos;
IF OBJECT_ID('categories', 'U') IS NOT NULL DROP TABLE categories;
IF OBJECT_ID('user_roles', 'U') IS NOT NULL DROP TABLE user_roles;
IF OBJECT_ID('users', 'U') IS NOT NULL DROP TABLE users;
GO

CREATE TABLE users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(120) NOT NULL,
    username NVARCHAR(60) NOT NULL UNIQUE,
    email NVARCHAR(120) NOT NULL UNIQUE,
    password_hash NVARCHAR(120) NOT NULL,
    role_name NVARCHAR(20) NOT NULL DEFAULT 'USER',
    active BIT NOT NULL DEFAULT 1,
    remember_token NVARCHAR(120) NULL,
    last_login_at DATETIME2 NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);

CREATE TABLE user_roles (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    role_name NVARCHAR(20) NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_user_roles_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE categories (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    name NVARCHAR(80) NOT NULL,
    description NVARCHAR(255) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT uq_categories_user_name UNIQUE (user_id, name),
    CONSTRAINT fk_categories_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE todos (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    category_id INT NULL,
    title NVARCHAR(150) NOT NULL,
    description NVARCHAR(1000) NULL,
    priority NVARCHAR(10) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    status NVARCHAR(15) NOT NULL CHECK (status IN ('PENDING', 'COMPLETED')),
    due_date DATE NULL,
    completed_at DATETIME2 NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_todos_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_todos_categories FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE INDEX idx_todos_user_status ON todos(user_id, status);
CREATE INDEX idx_todos_user_priority ON todos(user_id, priority);
CREATE INDEX idx_todos_due_date ON todos(due_date);

CREATE TABLE activity_logs (
    id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    action_type NVARCHAR(50) NOT NULL,
    entity_type NVARCHAR(50) NOT NULL,
    entity_id INT NULL,
    details NVARCHAR(500) NULL,
    created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT fk_activity_logs_users FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

INSERT INTO users (full_name, username, email, password_hash, role_name, active)
VALUES
('System Administrator', 'admin', 'admin@todoapp.local', '$2a$10$5/NFAi62MEnFdnvJqhRCTuNQsQwVh9RwGgX4u9ACGaok9Y41EYZTO', 'ADMIN', 1),
('Demo User', 'demo', 'demo@todoapp.local', '$2a$10$wDdSEDUXG3xG3azygV8jj.tmXPhAeGtwwJq3v1HxXROLzmJ0MyAVa', 'USER', 1);

INSERT INTO user_roles (user_id, role_name)
VALUES (1, 'ADMIN'), (2, 'USER');

INSERT INTO categories (user_id, name, description)
VALUES
(2, 'Work', 'Work related tasks'),
(2, 'Personal', 'Personal reminders'),
(1, 'Admin', 'Administration tasks');

INSERT INTO todos (user_id, category_id, title, description, priority, status, due_date)
VALUES
(2, 1, 'Prepare quarterly report', 'Compile KPIs and send to manager', 'HIGH', 'PENDING', DATEADD(day, 2, CAST(GETDATE() AS DATE))),
(2, 2, 'Buy groceries', 'Milk, bread, eggs, vegetables', 'MEDIUM', 'COMPLETED', DATEADD(day, -1, CAST(GETDATE() AS DATE))),
(2, 1, 'Review project backlog', 'Reorder stories for next sprint', 'LOW', 'PENDING', DATEADD(day, 5, CAST(GETDATE() AS DATE)));

INSERT INTO activity_logs (user_id, action_type, entity_type, entity_id, details)
VALUES
(2, 'CREATE', 'TODO', 1, 'Seeded todo created'),
(2, 'COMPLETE', 'TODO', 2, 'Seeded todo marked complete');
