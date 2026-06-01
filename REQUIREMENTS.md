# Project Requirements & Setup Guide

This project has been heavily optimized to run locally with minimum friction. The backend uses an embedded **H2 Database**, meaning you **do not** need to install, run, or configure a separate SQL Server to run this web application locally!

## 🛠 Prerequisites

Before you begin, ensure you have the following installed on your machine:

1. **Java Development Kit (JDK) 17 or higher**
   - [Download Java 17 (Adoptium/Temurin)](https://adoptium.net/temurin/releases/?version=17)
   - *Verify installation:* Open a terminal and run `java -version`.
2. **Apache Maven** (For building the Java project)
   - [Download Maven](https://maven.apache.org/download.cgi)
   - *Verify installation:* Open a terminal and run `mvn -version`.
3. **Apache Tomcat 10 or 11** (Application Web Server)
   - [Download Tomcat 11](https://tomcat.apache.org/download-11.cgi)
   - Note: Ensure Tomcat is properly configured to use your JDK 17+ installation.

---

## 🚀 Setup & Execution Steps

### Step 1: Build the Project
Open a terminal, navigate to the root directory of this project, and run the following Maven command to build the `.war` (Web Application Archive) executable file:
```bash
mvn clean package
```
This command will download the necessary libraries, compile the Java source code, process dependencies, and create a highly compact `todo-management-webapp.war` file inside a newly generated `target/` folder.

### Step 2: Deploy to Tomcat
Copy the generated `todo-management-webapp.war` file into the `webapps` directory inside your Tomcat installation:
- **macOS / Linux:** \`cp target/todo-management-webapp.war /path/to/tomcat/webapps/\`
- **Windows:** Copy `target\todo-management-webapp.war` into `C:\path\to\tomcat\webapps\`

### Step 3: Start the Tomcat Server
Start up your Tomcat server using the provided scripts in Tomcat's `bin` folder:
- **macOS / Linux:** Run `bin/startup.sh` from your Tomcat folder.
- **Windows:** Run `bin\startup.bat` from your Tomcat folder.

### Step 4: Access the Application
Once Tomcat has fully booted and unpacked the `.war` file, open your favorite web browser and navigate directly to:
👉 **[http://localhost:8080/todo-management-webapp/login](http://localhost:8080/todo-management-webapp/login)**

---

## 🔐 Default Login Credentials
Because the DB is fully embedded, the database tables and records are completely self-contained. The schema inserts initial "seed" accounts that you can use out-of-the-box.

**Administrator Account:**
- **Login ID**: `admin`
- **Password**: `Admin@12345`

**Demo User Account:**
- **Login ID**: `demo`
- **Password**: `Demo@12345`

---

## 🧹 Notes for Developers
- **The Database State:** The database is file-based (H2) and generates its persistent files within the `data/` directory at the root folder of this project when initialized.
    - *Need a fresh database?* Simply stop the Tomcat server, delete the `data/` folder in the project folder, and restart the server.
- **Security Dependency:** Password hashing is natively handled securely via a lightweight `jBCrypt` library, deliberately avoiding bulky framework dependencies (like Spring Security Core) keeping the Servlet ecosystem lean and compilation fast.
