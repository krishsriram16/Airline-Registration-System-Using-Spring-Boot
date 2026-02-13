-- Create database
CREATE DATABASE IF NOT EXISTS anime_db;

-- Create user and grant privileges
CREATE USER IF NOT EXISTS 'anime_user'@'localhost' IDENTIFIED BY 'anime_pass';
GRANT ALL PRIVILEGES ON anime_db.* TO 'anime_user'@'localhost';
FLUSH PRIVILEGES;
