USE library_db;
-- 1. 建库
CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARSET utf8mb4;
USE library_db;

-- 2. 建基础表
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

-- 3. 测试用户与图书
INSERT IGNORE INTO user (username, password, role) VALUES ('admin', '123456', 'admin');
INSERT IGNORE INTO user (username, password, role) VALUES ('reader1', '123456', 'reader');

INSERT IGNORE INTO book (isbn, title, author, publisher, stock, total) VALUES
('9787111111111', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', 5, 5),
('9787020000001', '红楼梦', '曹雪芹', '人民文学出版社', 3, 3),
('9787115428028', 'MySQL必知必会', 'Ben Forta', '人民邮电出版社', 4, 4);

-- 4. 图书分类（其他成员模块）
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

-- 5. 成员3：读者表（读者编号、借阅上限、状态）
CREATE TABLE IF NOT EXISTS reader (
  reader_id   INT PRIMARY KEY AUTO_INCREMENT,
  reader_no   VARCHAR(20) NOT NULL UNIQUE COMMENT '读者编号，如 R2024001',
  name        VARCHAR(50) NOT NULL,
  gender      VARCHAR(10),
  phone       VARCHAR(20),
  max_borrow  INT NOT NULL DEFAULT 5 COMMENT '同时可借数量上限',
  status      VARCHAR(10) NOT NULL DEFAULT 'normal' COMMENT 'normal 正常 / frozen 冻结',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_reader_name (name)
);

-- 6. 成员3：借阅记录表（借书见事务、续借次数、归还日期、状态）
CREATE TABLE IF NOT EXISTS borrow_record (
  borrow_id     INT PRIMARY KEY AUTO_INCREMENT,
  reader_id     INT NOT NULL,
  book_id       INT NOT NULL,
  borrow_date   DATE NOT NULL,
  due_date      DATE NOT NULL,
  return_date   DATE NULL,
  renew_count   INT NOT NULL DEFAULT 0,
  status        VARCHAR(10) NOT NULL DEFAULT 'borrowed' COMMENT 'borrowed 在借 / returned 已还 / overdue 逾期',
  INDEX idx_br_reader (reader_id),
  INDEX idx_br_book (book_id),
  INDEX idx_br_status (status),
  INDEX idx_br_borrow_date (borrow_date),
  CONSTRAINT fk_br_reader FOREIGN KEY (reader_id) REFERENCES reader (reader_id),
  CONSTRAINT fk_br_book FOREIGN KEY (book_id) REFERENCES book (book_id)
);

-- 7. 兼容成员5统计面板：把借阅记录、读者、图书拼成视图字段 reader_name / book_name
CREATE OR REPLACE VIEW borrow_records AS
SELECT
  r.name AS reader_name,
  b.title AS book_name,
  br.borrow_date,
  br.due_date,
  br.return_date
FROM borrow_record br
JOIN reader r ON br.reader_id = r.reader_id
JOIN book b ON br.book_id = b.book_id;

-- 8. 读者样例数据与登录账号：用户名 = 读者编号，初始密码 123456
INSERT IGNORE INTO reader (reader_no, name, gender, phone, max_borrow, status) VALUES
('R2024001', '张三', '男', '13800000001', 5, 'normal'),
('R2024002', '李四', '女', '13800000002', 5, 'normal'),
('R2024003', '王五', '男', '13800000003', 3, 'normal');

INSERT IGNORE INTO user (username, password, role, reader_id)
SELECT r.reader_no, '123456', 'reader', r.reader_id FROM reader r;
