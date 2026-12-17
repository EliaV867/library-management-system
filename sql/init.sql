-- ============================================================
-- 图书管理系统 · 最终统一版 init.sql
-- 合并：成员1(用户)、成员2(图书/分类)、成员3(读者/借阅)、成员4(罚款/预约)
-- ============================================================

-- ================= 1. 建库 =================
CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARSET utf8mb4;
USE library_db;

-- ================= 2. 用户表 =================
CREATE TABLE IF NOT EXISTS user (
  user_id    INT PRIMARY KEY AUTO_INCREMENT,
  username   VARCHAR(50) NOT NULL UNIQUE,
  password   VARCHAR(100) NOT NULL,
  role       VARCHAR(10) NOT NULL,
  reader_id  INT
);

-- ================= 3. 分类表（成员2） =================
CREATE TABLE IF NOT EXISTS category (
  category_id INT PRIMARY KEY AUTO_INCREMENT,
  name        VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称，如：文学、计算机',
  description VARCHAR(200) COMMENT '分类说明，可为空'
);

-- ================= 4. 图书表（成员2） =================
CREATE TABLE IF NOT EXISTS book (
  book_id     INT PRIMARY KEY AUTO_INCREMENT,
  isbn        VARCHAR(20) NOT NULL UNIQUE COMMENT 'ISBN，唯一',
  title       VARCHAR(100) NOT NULL COMMENT '书名',
  author      VARCHAR(50) COMMENT '作者',
  publisher   VARCHAR(100) COMMENT '出版社',
  category_id INT COMMENT '所属分类 id',
  stock       INT DEFAULT 0 COMMENT '当前可借数量',
  total       INT DEFAULT 0 COMMENT '馆藏总数'
);

-- 外键：book.category_id -> category.category_id（防重复添加）
SET @fk_exists := (
  SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
  WHERE CONSTRAINT_SCHEMA = DATABASE()
    AND TABLE_NAME = 'book'
    AND CONSTRAINT_NAME = 'fk_book_category'
);
SET @ddl := IF(@fk_exists = 0,
  'ALTER TABLE book ADD CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES category(category_id) ON DELETE SET NULL ON UPDATE CASCADE',
  'SELECT ''外键已存在，跳过'' AS msg');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ================= 5. 读者表（成员3） =================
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

-- ================= 6. 借阅记录表（成员3） =================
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

-- ================= 7. 罚款表（成员4） =================
CREATE TABLE IF NOT EXISTS fine_record (
  fine_id      INT NOT NULL AUTO_INCREMENT,
  borrow_id    INT NOT NULL,
  reader_id    INT NOT NULL,
  overdue_days INT NOT NULL,
  fine_amount  DECIMAL(8,2) NOT NULL,
  fine_date    DATE NOT NULL,
  is_paid      INT NOT NULL DEFAULT 0,
  PRIMARY KEY (fine_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ================= 8. 预约表（成员4） =================
CREATE TABLE IF NOT EXISTS reservation (
  reservation_id INT NOT NULL AUTO_INCREMENT,
  reader_id      INT NOT NULL,
  book_id        INT NOT NULL,
  reserve_date   DATE NOT NULL,
  status         VARCHAR(10) NOT NULL DEFAULT '预约中',
  PRIMARY KEY (reservation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ================= 9. 视图：成员5报表用（借阅记录复数表） =================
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

-- ================= 10. 初始化测试数据 =================

-- 10.1 分类
INSERT IGNORE INTO category (name, description) VALUES
('文学',   '小说、散文、诗歌等'),
('计算机', '编程、算法、数据库、网络等'),
('历史',   '中外历史、人物传记'),
('科学',   '自然科学、科普读物'),
('教育',   '教材、教辅、考试用书');

-- 10.2 管理员
INSERT IGNORE INTO user (username, password, role) VALUES ('admin', '123456', 'admin');

-- 10.3 读者
INSERT IGNORE INTO reader (reader_no, name, gender, phone, max_borrow, status) VALUES
('R2024001', '张三', '男', '13800000001', 5, 'normal'),
('R2024002', '李四', '女', '13800000002', 5, 'normal'),
('R2024003', '王五', '男', '13800000003', 3, 'frozen'),
('R2024004', '赵六', '女', '13800000004', 5, 'normal'),
('R2024005', '钱七', '男', '13800000005', 5, 'normal');

-- 10.4 读者登录账号（用户名=读者编号，密码123456）
INSERT IGNORE INTO user (username, password, role, reader_id)
SELECT r.reader_no, '123456', 'reader', r.reader_id FROM reader r;

-- 10.5 图书（12本）
INSERT IGNORE INTO book (isbn, title, author, publisher, category_id, stock, total) VALUES
('9787020000001', '红楼梦', '曹雪芹', '人民文学出版社', 1, 3, 3),
('9787020000002', '西游记', '吴承恩', '人民文学出版社', 1, 4, 4),
('9787020000003', '活着', '余华', '作家出版社', 1, 5, 5),
('9787020000004', '平凡的世界', '路遥', '北京十月文艺出版社', 1, 2, 2),
('9787111111111', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', 2, 4, 5),
('9787115428028', 'MySQL必知必会', 'Ben Forta', '人民邮电出版社', 2, 3, 3),
('9787111456000', '算法导论', 'Thomas H. Cormen', '机械工业出版社', 2, 2, 2),
('9787111609176', '深入理解Java虚拟机', '周志明', '机械工业出版社', 2, 1, 1),
('9787101003048', '史记', '司马迁', '中华书局', 3, 2, 2),
('9787508647357', '人类简史', '尤瓦尔·赫拉利', '中信出版社', 3, 4, 4),
('9787535732309', '时间简史', '史蒂芬·霍金', '湖南科学技术出版社', 4, 3, 3),
('9787040000001', '高等数学（上册）', '同济大学数学系', '高等教育出版社', 5, 10, 10);

-- 10.6 借阅记录
INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, return_date, status)
SELECT r.reader_id, b.book_id, '2025-10-21', '2025-11-20', NULL, 'borrowed'
FROM reader r, book b WHERE r.reader_no = 'R2024001' AND b.isbn = '9787111111111';

INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, return_date, status)
SELECT r.reader_id, b.book_id, '2025-12-01', '2025-12-31', NULL, 'borrowed'
FROM reader r, book b WHERE r.reader_no = 'R2024002' AND b.isbn = '9787020000001';

INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, return_date, status)
SELECT r.reader_id, b.book_id, '2025-09-01', '2025-10-01', '2025-09-25', 'returned'
FROM reader r, book b WHERE r.reader_no = 'R2024001' AND b.isbn = '9787111456000';

INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, return_date, status)
SELECT r.reader_id, b.book_id, '2025-10-25', '2025-11-24', NULL, 'borrowed'
FROM reader r, book b WHERE r.reader_no = 'R2024004' AND b.isbn = '9787020000003';

INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, return_date, status)
SELECT r.reader_id, b.book_id, '2025-12-05', '2026-01-04', NULL, 'borrowed'
FROM reader r, book b WHERE r.reader_no = 'R2024005' AND b.isbn = '9787115428028';

INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, return_date, status)
SELECT r.reader_id, b.book_id, '2025-08-10', '2025-09-09', '2025-09-01', 'returned'
FROM reader r, book b WHERE r.reader_no = 'R2024002' AND b.isbn = '9787508647357';

INSERT INTO borrow_record (reader_id, book_id, borrow_date, due_date, return_date, status)
SELECT r.reader_id, b.book_id, '2025-07-15', '2025-08-14', '2025-08-10', 'returned'
FROM reader r, book b WHERE r.reader_no = 'R2024004' AND b.isbn = '9787111111111';

-- 10.7 罚款记录
INSERT INTO fine_record (borrow_id, reader_id, overdue_days, fine_amount, fine_date, is_paid)
SELECT br.borrow_id, br.reader_id, 25, 12.50, '2025-12-15', 0
FROM borrow_record br
JOIN reader r ON br.reader_id = r.reader_id
WHERE r.reader_no = 'R2024001' AND br.return_date IS NULL
LIMIT 1;

INSERT INTO fine_record (borrow_id, reader_id, overdue_days, fine_amount, fine_date, is_paid)
SELECT br.borrow_id, br.reader_id, 21, 10.50, '2025-12-15', 0
FROM borrow_record br
JOIN reader r ON br.reader_id = r.reader_id
WHERE r.reader_no = 'R2024004' AND br.return_date IS NULL
LIMIT 1;

-- 自检
SELECT category_id, name FROM category;
SELECT book_id, isbn, title, stock FROM book;