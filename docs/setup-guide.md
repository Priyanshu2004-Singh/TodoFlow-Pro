# Setup Guide

1. Install Java 17 or later.
2. Install Maven 3.9+.
3. Install Apache Tomcat 10 or later.
4. Install Microsoft SQL Server 2019 or later.
5. Run `database/schema.sql` in SQL Server Management Studio or Azure Data Studio. The script creates the login, database, tables, constraints, and seed data.
6. Review `src/main/resources/db.properties` and update the URL, username, and password only if your SQL Server settings differ.
7. Build the application with `mvn clean package`.
8. Deploy the generated WAR from `target/todo-management-webapp.war` to Tomcat.
9. Open `http://localhost:8080/todo-management-webapp` in a browser.
10. Sign in with `admin / Admin@12345` or `demo / Demo@12345`.
