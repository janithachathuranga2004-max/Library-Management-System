# Library Management System

A Java Swing desktop application connected to MySQL using JDBC. It demonstrates basic library workflows.

## Features
- Add, view, search, update and delete books
- Add and view members
- Issue books to members
- Return issued books
- Automatically update available book quantities
- Display borrowing history and status

## Technologies
- Java 17+
- Java Swing
- MySQL
- JDBC
- Maven

## Requirements
Install a JDK, Maven, and MySQL (or XAMPP with MySQL enabled).

## Database setup
1. Start MySQL.
2. Open phpMyAdmin or the MySQL command line.
3. Import `database/library_management.sql`.
4. Open `src/main/java/com/janitha/library/DBConnection.java`.
5. Set `USER` and `PASSWORD` to match your local MySQL configuration.

Default XAMPP settings are often `root` with an empty password, but check your own setup.

## Run
Open a terminal in the project folder and run:

```bash
mvn clean compile
mvn exec:java
```

## How to use
1. In **Books**, add books. Select a row to load its details before updating or deleting.
2. In **Members**, add library members.
3. In **Issue / Return**, enter an existing Book ID and Member ID to issue a book.
4. Select an `ISSUED` record and click **Return Selected** to return it.

The SQL script inserts one sample book and one sample member. You can use their displayed IDs in the application.

## Notes
- This is an educational project, not a production library system.
- It does not include user authentication or fine calculation.
- Keep database passwords private. Do not commit real credentials to a public repository.

## Author
M.A. Janitha Chathuranga
BICT Undergraduate - University of Vavuniya
