-- Optional: run once in MySQL Workbench or the mysql shell.
-- The app also creates the main database automatically, but explicit setup is clearer.
CREATE DATABASE IF NOT EXISTS medlogix      CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS medlogix_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

-- Optional dedicated user (replace the password):
-- CREATE USER 'medlogix'@'localhost' IDENTIFIED BY 'choose-a-password';
-- GRANT ALL PRIVILEGES ON medlogix.*      TO 'medlogix'@'localhost';
-- GRANT ALL PRIVILEGES ON medlogix_test.* TO 'medlogix'@'localhost';
