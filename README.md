# ☁️ Cloud Drive Application

A secure cloud file storage application built with Spring Boot, AWS S3, and MySQL RDS.

## 🚀 Features
- User Authentication & Authorization
- Secure File Upload/Download to AWS S3
- File Metadata Management
- Responsive Web UI with Bootstrap
- AWS RDS MySQL Database
- Deployed on AWS EC2

## 🛠️ Tech Stack
- **Backend:** Spring Boot 3, Spring Security, Spring Data JPA
- **Frontend:** Thymeleaf, Html, Bootstrap 5
- **Database:** AWS RDS MySQL
- **Cloud:** AWS EC2, S3, IAM
- **Security:** BCrypt Password Encryption, JWT (Planned)

## 🚀 Deployment
- **Backend:** AWS EC2 Instance
- **Database:** AWS RDS MySQL
- **File Storage:** AWS S3 Bucket
- **Access:** http://your-ec2-ip:8080

## 🔧 Setup & Installation
1. Clone repository
2. Configure AWS credentials
3. Update application.properties
4. Run: `mvn spring-boot:run`