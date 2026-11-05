# Traffic Management System — Cheat Sheet

## Quick start on Pop!_OS or Ubuntu

Install the JDK and MySQL Server, then start MySQL.

```bash
sudo apt update
sudo apt install default-jdk mysql-server
sudo systemctl start mysql
```

From the repository folder, import the schema once.

```bash
sudo mysql < database.sql
```

Set the app's MySQL username and password in `src/DatabaseCredentials.java`. The account needs SELECT, INSERT, UPDATE, and DELETE access to `traffic_management`. Keep your local password out of Git commits.

Compile and run from the repository folder. The classpath below supports either a driver JAR in `lib/` or the Connector/J package installed on this machine.

```bash
mkdir -p out
javac -d out src/*.java &&
java -cp 'out:lib/*:/usr/share/java/mysql-connector-j-26.10.0.jar' TrafficManagementSystem
```

If your installed Connector/J only has a versioned filename, use that full JAR path in the command or place the JAR in `lib/`.

## 1. What does the project do?

This desktop application stores traffic violation records and traffic signal timings. It has three tabs:

- **Traffic Violations:** vehicle number, driver name, violation, fine amount, and whether the fine is paid.
- **Traffic Signals:** intersection name and red, yellow, and green durations in seconds.
- **Repeat Violations:** groups vehicles with two or more violations and shows their unpaid fine count and outstanding amount. It refreshes when opened.

The Violations and Signals tabs support add, view, update, delete, live search, and sorting by column. The overview shows unpaid fines or average signal cycle time across all loaded records. Search changes the visible rows and the result count. Data is saved in MySQL, so it remains after the application closes. Signal timings are only stored; the program does not operate actual signals.

## 2. Files

- `src/TrafficManagementSystem.java`: creates the window and tabs. Its `RecordsPanel` class builds the forms and table and handles the buttons and SQL operations.
- `src/Database.java`: provides the `connect()` method. `src/DatabaseCredentials.java` stores the connection details and is included in the repository.
- `database.sql`: creates the database and the two tables.
- `README.md`: explains installation, setup, and running the application.
- `lib/`: place the MySQL Connector/J JAR here. It is downloaded separately.

## 3. Technologies and concepts

- **Java:** the programming language used for the application.
- **Swing:** Java's library for desktop interfaces. `JFrame` is the window, `JTabbedPane` holds the tabs, `JTextField` accepts text, `JButton` handles clicks, and `JTable` displays rows.
- **MySQL:** the database server that stores the records.
- **JDBC:** the Java API used to connect to a database and execute SQL. Connector/J is MySQL's JDBC driver.
- **OOP:** `TrafficManagementSystem` extends `JFrame` and `RecordsPanel` extends `JPanel`. Each object groups related data and methods. Both tabs use the same panel class with different labels and database columns.
- **Events:** clicking a button calls an action listener, which runs a method such as `addRecord()` or `deleteRecord()`.

## 4. Database tables

`violations` has an automatically generated `id`, `vehicle_number`, `driver_name`, `violation`, `fine_amount`, and `payment_status`. A fine uses `DECIMAL(10,2)` for money.

`signals` has an automatically generated `id`, `intersection_name`, and durations in `red_seconds`, `yellow_seconds`, and `green_seconds`. Durations are stored as whole numbers.

The ID is the primary key: it identifies each row. The two tables are independent in this simple project.

## 5. How a button click reaches the database

1. The user enters values and clicks **Add**.
2. `validateForm()` checks required fields and numeric values.
3. `Database.connect()` uses `DriverManager.getConnection()` with the database URL, username, and password.
4. `addRecord()` prepares an `INSERT` statement. Question marks are placeholders; `setValues()` supplies the actual values.
5. `executeUpdate()` runs the SQL. `loadRecords()` then reads the rows using `SELECT` and updates the table.
6. The try-with-resources blocks close connections and statements automatically, even if an SQL error happens.

**Update** and **Delete** use the selected row's ID in a `WHERE` clause. **Refresh** fetches the current records. Errors appear in a message dialog.

## 6. SQL operations

- `INSERT`: adds a row.
- `SELECT`: reads rows.
- `UPDATE`: changes a selected row.
- `DELETE`: removes a selected row.

These four actions are commonly called **CRUD**: Create, Read, Update, Delete. `PreparedStatement` keeps the values separate from the SQL command; it also helps prevent SQL injection.

## 7. Demonstration

1. Set up the database and run the application as described in `README.md`.
2. Add a violation with vehicle `TN01AB1234`, a driver name, `Helmet violation`, a fine, and `Unpaid`.
3. Select the row, change the payment status to `Paid`, and click **Update**.
4. Add an intersection with red, yellow, and green durations, then select it and change a duration.
5. Close and reopen the program to show that the records persist. Select a sample row and delete it.

## 8. Possible viva questions

**Why did you use Swing?** It is included with Java and provides components for building a desktop interface.

**What is JDBC?** Java Database Connectivity is an API that lets Java programs connect to and work with databases.

**Why is Connector/J needed?** It is the MySQL driver that implements the JDBC connection for MySQL.

**What is a primary key?** A column that uniquely identifies a row; here each table has an auto-incrementing `id`.

**Why use a prepared statement?** It supplies values separately from SQL, handles them safely, and helps prevent SQL injection.

**What happens if the database is unavailable?** JDBC raises an `SQLException`, which the program catches and displays in a dialog.

**Why use `BigDecimal` for the fine?** Decimal values are more appropriate for money than binary floating-point values such as `double`.

**What could be improved later?** Separate the interface and database code into more classes, add searching and user login, and store credentials outside source code.
