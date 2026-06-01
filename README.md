# Todo Management Web Application

Enterprise-level Todo Management Web Application built with Java 17, Servlets, JSP, JDBC, Microsoft SQL Server, Apache Tomcat 10+, Bootstrap 5, Font Awesome, and MVC architecture.

## What is included
- Maven WAR project structure
- SQL Server schema and seed data
- Tomcat context resource configuration
- Session-based authentication groundwork
- Database-ready application structure for MVC, DAO, and service layers

## Default database configuration
- Database: `todo_management_db`
- JDBC URL: `jdbc:sqlserver://localhost:1433;databaseName=todo_management_db;encrypt=true;trustServerCertificate=true;loginTimeout=30`
- Username: `todoapp_user`
- Password: `TodoApp@12345`

The database script creates the SQL login and database user automatically.

## Setup overview
1. Install Java 17+, Maven, Apache Tomcat 10+, and Microsoft SQL Server.
2. Create the SQL Server login and database using `database/schema.sql`.
3. Update `src/main/resources/db.properties` if your database host or credentials differ.
4. Deploy the WAR to Tomcat.

## Screenshots description
- Login screen with centered glassmorphism card, validation messages, and remember-me checkbox.
- Dashboard with task summary cards, activity feed, and Chart.js analytics.
- Todo board with filters, search, pagination, and modal-driven forms.
- Admin dashboard with user list, management actions, and system metrics.

## Seed credentials
- Admin: `admin` / `Admin@12345`
- Demo user: `demo` / `Demo@12345`

## Deployment guide
- Build with `mvn clean package`.
- Copy the generated WAR from `target/` to Tomcat's `webapps/` directory.
- Ensure SQL Server is running and the Tomcat context resource is available.
- Start Tomcat and open the application in the browser.
