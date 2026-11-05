# Project Guide

## What this project is

This is a beginner-level Java Swing desktop application for recording traffic violations and signal timings. It uses MySQL through JDBC. Signal timings are records only; the application does not control real traffic lights. Keep future changes simple and suitable for a second-year project.

## What needs to be installed

- A Java Development Kit (JDK), version 8 or later, providing `java` and `javac`.
- MySQL Server and a MySQL account that can create and use the database.
- MySQL Connector/J, the JDBC driver. Download the platform-independent archive from <https://dev.mysql.com/downloads/connector/j/>, extract it, and put the JAR in `lib/`. The JAR is not stored in Git.
- Optionally, MySQL Workbench to run the SQL script through a graphical interface.

## Set up and start

1. Start MySQL. On Ubuntu with a systemd-managed MySQL installation, use `sudo systemctl start mysql`; on other systems use the service manager for that installation.
2. From the project folder, create the database and tables once:

   ```sh
   mysql -u root -p < database.sql
   ```

   Enter the MySQL password when prompted. Alternatively, open and run `database.sql` in MySQL Workbench. The script does not erase existing records.
3. Check `src/DatabaseCredentials.java`: its URL, username, and password must match the local MySQL server. The current credentials are included in the repository, so repository access grants access to them. Change them if using a different MySQL installation.
4. Compile and launch from the project folder. Replace the JAR name with the actual Connector/J filename in `lib/`.

   Linux/macOS:

   ```sh
   mkdir -p out
   javac -d out src/*.java
   java -cp "out:lib/mysql-connector-j-8.4.0.jar" TrafficManagementSystem
   ```

   Windows Command Prompt:

   ```bat
   mkdir out
   javac -d out src\*.java
   java -cp "out;lib\mysql-connector-j-8.4.0.jar" TrafficManagementSystem
   ```

## Use and stop

- Choose **Traffic Violations** or **Traffic Signals**. Fill in the fields and click **Add**. Select a row to edit it and click **Update**, or click **Delete** and confirm. **Clear** resets the form and **Refresh** reloads the table.
- Close the application window to stop the Java program. If it was launched from a terminal, Ctrl+C also stops it.
- If MySQL is no longer needed by this or other applications, stop the service using the system's service manager; on Ubuntu with systemd, `sudo systemctl stop mysql`. Stopping the service does not delete the saved data. Start it again before using the application.
- To remove the compiled output only, delete the `out/` folder. Do not drop the database unless the user explicitly wants to delete saved records.

## Troubleshooting and checks

If there is a database error, check that MySQL is running, the database script has been run, the credentials and port match, and the Connector/J JAR is on the runtime classpath. Compile using the commands above. Test CRUD operations in both tabs and confirm that invalid or empty fields show an error. See `README.md` for setup and `cheatsheet.md` for explanations and viva questions.
