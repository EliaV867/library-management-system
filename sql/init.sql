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

CREATE TABLE IF NOT EXISTS category (
  category_id INT PRIMARY KEY AUTO_INCREMENT,
  name        VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称，如：文学、计算机',
  description VARCHAR(200) COMMENT '分类说明，可为空'
);

INSERT IGNORE INTO category (name, description) VALUES
('文学',   '小说、散文、诗歌等'),
('计算机', '编程、算法、数据库、网络等'),
('历史',   '中外历史、人物传记'),
('科学',   '自然科学、科普读物'),
('教育',   '教材、教辅、考试用书');

SET @fk_exists := (
  SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
  WHERE CONSTRAINT_SCHEMA = 'library_db'
    AND TABLE_NAME = 'book'
    AND CONSTRAINT_NAME = 'fk_book_category'
);
SET @ddl := IF(@fk_exists = 0,
  'ALTER TABLE book ADD CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES category(category_id) ON DELETE SET NULL ON UPDATE CASCADE',
  'SELECT ''外键已存在，跳过'' AS msg');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT category_id, name, description FROM category;