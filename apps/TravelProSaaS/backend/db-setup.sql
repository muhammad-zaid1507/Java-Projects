-- Run this ONCE as MySQL root to create a dedicated user + database for TravelPro.
-- In MySQL Workbench: open this file, connect as root, and click Execute (lightning bolt).
-- Or CLI:  mysql -u root -p < db-setup.sql

CREATE DATABASE IF NOT EXISTS travelpro
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'travelpro'@'localhost' IDENTIFIED BY 'TravelPro#2026';

GRANT ALL PRIVILEGES ON travelpro.* TO 'travelpro'@'localhost';

FLUSH PRIVILEGES;
