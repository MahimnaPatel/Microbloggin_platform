CREATE DATABASE IF NOT EXISTS csx370_mb_platform;
USE csx370_mb_platform;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS post_hashtag;
DROP TABLE IF EXISTS hashtag;
DROP TABLE IF EXISTS bookmark;
DROP TABLE IF EXISTS likes;
DROP TABLE IF EXISTS follows;
DROP TABLE IF EXISTS post;
DROP TABLE IF EXISTS user;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE user (
    userId INT AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    firstName VARCHAR(255) NOT NULL,
    lastName VARCHAR(255) NOT NULL,
    PRIMARY KEY (userId),
    UNIQUE (username)
);

CREATE TABLE post (
    postId INT AUTO_INCREMENT,
    userId INT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_comment BOOLEAN DEFAULT FALSE,
    parent_id INT NULL,
    PRIMARY KEY (postId),
    FOREIGN KEY (userId) REFERENCES user(userId) ON DELETE CASCADE,
    FOREIGN KEY (parent_id) REFERENCES post(postId) ON DELETE CASCADE
);

CREATE TABLE hashtag (
    id INT AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    PRIMARY KEY (id)
);

CREATE TABLE post_hashtag (
    postId INT,
    hashtag_id INT,
    PRIMARY KEY (postId, hashtag_id),
    FOREIGN KEY (postId) REFERENCES post(postId) ON DELETE CASCADE,
    FOREIGN KEY (hashtag_id) REFERENCES hashtag(id) ON DELETE CASCADE
);

CREATE TABLE likes (
    userId INT,
    postId INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (userId, postId),
    FOREIGN KEY (userId) REFERENCES user(userId) ON DELETE CASCADE,
    FOREIGN KEY (postId) REFERENCES post(postId) ON DELETE CASCADE
);

CREATE TABLE bookmark (
    userId INT,
    postId INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (userId, postId),
    FOREIGN KEY (userId) REFERENCES user(userId) ON DELETE CASCADE,
    FOREIGN KEY (postId) REFERENCES post(postId) ON DELETE CASCADE
);

CREATE TABLE follows (
    followerId INT,
    followingId INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (followerId, followingId),
    FOREIGN KEY (followerId) REFERENCES user(userId) ON DELETE CASCADE,
    FOREIGN KEY (followingId) REFERENCES user(userId) ON DELETE CASCADE
);

INSERT INTO user (userId, username, password, firstName, lastName) VALUES
(1, 'testuser', 'password123', 'Test', 'User'),
(2, 'john', 'password123', 'John', 'Doe'),
(3, 'jane', 'password123', 'Jane', 'Smith'),
(4, 'alex', 'password123', 'Alex', 'Brown');

INSERT INTO post (postId, userId, content, is_comment, parent_id) VALUES
(1, 1, 'I love food and travel #food #travel', FALSE, NULL),
(2, 2, 'UGA is great #uga', FALSE, NULL),
(3, 3, 'Coding all day #coding', FALSE, NULL),
(4, 1, 'Having fun today #fun', FALSE, NULL),
(5, 2, 'Studying with friends #school #uga', FALSE, NULL),
(6, 4, 'Building this app has been fun #coding #school', FALSE, NULL),
(7, 3, 'Nice post!', TRUE, 1),
(8, 1, 'Agreed', TRUE, 2);

INSERT INTO hashtag (id, name) VALUES
(1, 'food'),
(2, 'travel'),
(3, 'uga'),
(4, 'coding'),
(5, 'fun'),
(6, 'school');

INSERT INTO post_hashtag (postId, hashtag_id) VALUES
(1, 1),
(1, 2),
(2, 3),
(3, 4),
(4, 5),
(5, 3),
(5, 6),
(6, 4),
(6, 6);

INSERT INTO likes (userId, postId) VALUES
(1, 2),
(1, 3),
(2, 1),
(2, 4),
(3, 1),
(3, 2),
(4, 3);

INSERT INTO bookmark (userId, postId) VALUES
(1, 3),
(1, 5),
(2, 1),
(3, 4);

INSERT INTO follows (followerId, followingId) VALUES
(1, 2),
(1, 3),
(2, 1),
(3, 1),
(4, 1);

ALTER TABLE user AUTO_INCREMENT = 5;
ALTER TABLE post AUTO_INCREMENT = 9;
ALTER TABLE hashtag AUTO_INCREMENT = 7;