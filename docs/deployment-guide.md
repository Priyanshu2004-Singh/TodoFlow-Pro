# Deployment Guide

## Local Tomcat Deployment

1. Make sure SQL Server is running and the `todo_management_db` database exists.
2. Run `mvn clean package` from the project root.
3. Copy `target/todo-management-webapp.war` into the `webapps` directory of Tomcat 10+.
4. Confirm the Tomcat context resource in `src/main/webapp/META-INF/context.xml` matches your SQL Server connection details.
5. Start Tomcat.
6. Open the application in a browser and verify login, todo CRUD, and dashboard pages.

## Tomcat Notes
- The app uses Jakarta Servlet and JSP APIs, so Tomcat 10+ is required.
- The SQL Server JDBC driver is packaged with the WAR.
- Remember-me authentication relies on the `remember_token` column in the `users` table.
