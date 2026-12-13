USE library_db;
-- 1. 建库
CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARSET utf8mb4;
USE library_db;

-- 2. 建表
CREATE TABLE IF NOT EXISTS user (
  user_id    INT PRIMARY KEY AUTO_INCREMENT,
  username   VARCHAR(50) NOT NULL UNIQUE,
  password   VARCHAR(100) NOT NULL,
  role       VARCHAR(10) NOT NULL,
  reader_id  INT
);

CREATE TABLE IF NOT EXISTS book (
  book_id     INT PRIMARY KEY AUTO_INCREMENT,
  isbn        VARCHAR(20) NOT NULL UNIQUE,
  title       VARCHAR(100) NOT NULL,
  author      VARCHAR(50),
  publisher   VARCHAR(100),
  category_id INT,
  stock       INT DEFAULT 0,
  total       INT DEFAULT 0
);

-- 3. 插入测试数据
INSERT INTO user (username, password, role) VALUES ('admin', '123456', 'admin');
INSERT INTO user (username, password, role) VALUES ('reader1', '123456', 'reader');

INSERT INTO book (isbn, title, author, publisher, stock, total) VALUES 
('9787111111111', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', 5, 5),
('9787020000001', '红楼梦', '曹雪芹', '人民文学出版社', 3, 3);