# Placement Management System

This project is a full-stack placement management system built with Spring Boot 3, MySQL, Spring Security, JWT authentication, and Bootstrap frontend pages.

Setup:

1. Ensure Java 17 and Maven installed.
2. Create MySQL database or run `db.sql`.
3. Update `src/main/resources/application.properties` with DB credentials.
4. Build and run:

```bash
mvn clean package
java -jar target/placement-management-1.0.0.jar
```

Default admin user:

```text
email: admin@placement.com
password: Admin@123
```

Frontend pages are in `src/main/resources/static`.

Available frontend pages:
- `/` - Login page
- `/student.html` - Student dashboard
- `/company.html` - Company dashboard
- `/admin.html` - Admin dashboard
- `/student-profile.html` - Student profile management
- `/company-profile.html` - Company profile management
