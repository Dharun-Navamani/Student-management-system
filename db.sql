-- MySQL schema for Placement Management System
CREATE DATABASE IF NOT EXISTS placement_db;
USE placement_db;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255),
  cgpa DOUBLE,
  branch VARCHAR(255),
  resume_path VARCHAR(1024),
  CONSTRAINT fk_student_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS companies (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255),
  description TEXT,
  website VARCHAR(255),
  CONSTRAINT fk_company_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS jobs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255),
  description TEXT,
  min_cgpa DOUBLE,
  posted_at DATETIME,
  company_id BIGINT,
  CONSTRAINT fk_job_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS applications (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id BIGINT,
  job_id BIGINT,
  status VARCHAR(50),
  applied_at DATETIME,
  CONSTRAINT fk_app_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  CONSTRAINT fk_app_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS resumes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  filename VARCHAR(255),
  path VARCHAR(1024),
  student_id BIGINT,
  CONSTRAINT fk_resume_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS placement_reports (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255),
  report_date DATE,
  content TEXT
);
