# Traffic Management System

A simple Java Swing desktop application for storing traffic violations and signal timings in MySQL. It is intended as a classroom project; it does not control real traffic lights.

## Requirements

- JDK 8 or newer (the JDK includes `java` and `javac`).
- MySQL Server and a MySQL account that can create and use the database.
- MySQL Connector/J, the JDBC driver. Download the platform-independent archive from the [official MySQL Connector/J download page](https://dev.mysql.com/downloads/connector/j/) and extract its `.jar` file into the `lib` folder.

## Setup

1. Start the MySQL server. Run `database.sql` using MySQL Workbench, or from a terminal in this project folder:

   ```sh
   mysql -u root -p < database.sql
   ```

2. Copy `src/DatabaseCredentials.example` to `src/DatabaseCredentials.java`, then set `USER` and `PASSWORD` in the new file to your MySQL account details. The credentials file is excluded from Git. If MySQL runs on another host or port, update `URL` too. Avoid sharing real passwords when submitting or publishing your project.
3. Compile and run from the project folder, replacing `lib/mysql-connector-j.jar` below with the actual name of the extracted JAR.

   **Windows Command Prompt:**

   ```bat
   mkdir out
   javac -d out src\*.java
   java -cp "out;lib\mysql-connector-j.jar" TrafficManagementSystem
   ```

   **Linux or macOS:**

   ```sh
   mkdir -p out
   javac -d out src/*.java
   java -cp "out:lib/mysql-connector-j.jar" TrafficManagementSystem
   ```

   The Connector/J JAR is needed at runtime, not when compiling this project. Use a Connector/J version compatible with your Java and MySQL versions.

## Using the application

Choose either tab. Fill in the fields and click **Add**. Select a row to load it into the form, edit it and click **Update**, or click **Delete** and confirm. **Clear** resets the form; **Refresh** reloads saved rows. Signal durations are positive whole seconds and fines may have up to two decimal places.

If you see a database error, check that MySQL is running, `database.sql` ran successfully, the credentials and port are correct, and the Connector/J JAR is on the runtime classpath. The tables are created only if they do not already exist; running the script again does not erase saved data.

See [cheatsheet.md](cheatsheet.md) for a walkthrough and viva preparation.
