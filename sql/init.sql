-- 创建数据库
CREATE DATABASE IF NOT EXISTS book_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE book_db;

-- 图书分类表
CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    sort INT DEFAULT 0 COMMENT '排序',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书分类表';

-- 图书表
CREATE TABLE IF NOT EXISTS book (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) NOT NULL COMMENT '作者',
    isbn VARCHAR(20) COMMENT 'ISBN号',
    category_id BIGINT COMMENT '分类ID',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_date DATE COMMENT '出版日期',
    price DECIMAL(10,2) COMMENT '价格',
    stock INT DEFAULT 0 COMMENT '库存数量',
    description TEXT COMMENT '简介',
    status TINYINT DEFAULT 1 COMMENT '状态(0-下架 1-上架)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_id (category_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- 借阅记录表
CREATE TABLE IF NOT EXISTS borrow_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL COMMENT '图书ID',
    user_name VARCHAR(50) NOT NULL COMMENT '借阅人',
    borrow_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '借阅时间',
    return_time DATETIME COMMENT '归还时间',
    status TINYINT DEFAULT 0 COMMENT '状态(0-借出 1-已还)',
    INDEX idx_book_id (book_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

-- 初始分类数据
INSERT INTO category (name, sort) VALUES
('计算机科学', 1),
('文学小说', 2),
('历史人文', 3),
('经济管理', 4),
('科学技术', 5);

-- 初始图书数据
INSERT INTO book (title, author, isbn, category_id, publisher, publish_date, price, stock, description) VALUES
('深入理解Java虚拟机', '周志明', '978-7-111-42124-2', 1, '机械工业出版社', '2019-12-01', 129.00, 10, 'Java虚拟机领域经典著作'),
('Spring实战(第5版)', 'Craig Walls', '978-7-115-51459-3', 1, '人民邮电出版社', '2019-09-01', 99.00, 8, '全面讲解Spring框架的使用方法'),
('活着', '余华', '978-7-5302-1559-4', 2, '北京十月文艺出版社', '2017-06-01', 45.00, 20, '余华代表作，展现了生命的韧性与力量'),
('人类简史', '尤瓦尔·赫拉利', '978-7-5086-6075-9', 3, '中信出版社', '2017-02-01', 68.00, 15, '从宇宙大爆炸到21世纪的人类发展史'),
('经济学原理(第7版)', '曼昆', '978-7-301-25058-4', 4, '北京大学出版社', '2015-05-01', 88.00, 5, '全球最受欢迎的经济学入门教材'),
('算法导论(第3版)', 'Thomas H.Cormen', '978-7-111-40701-4', 1, '机械工业出版社', '2013-01-01', 128.00, 6, '计算机算法领域的经典参考书');
