# Smart Library Management System

A **Java, JDBC, and MySQL** application for managing book inventory, student registration, book issue/return tracking, and automated overdue fine calculation.

## Tech Stack
- **Language:** Core Java (OOP, Collections, `java.time`, Exception Handling)
- **Database:** MySQL (Normalized Schema, Primary & Foreign Keys, `INNER JOIN`, CRUD)
- **Connectivity:** JDBC (`PreparedStatement`, Transactions)

## Project Structure
- `schema.sql` — Relational database schema (`books`, `students`, `issued_books`), seed data, and reporting `JOIN` query.
- `src/DBConnection.java` — JDBC MySQL connection helper.
- `src/LibraryService.java` — Core business logic for CRUD operations, search, issue/return transactions, and fine calculation.
- `src/Main.java` — Menu-driven console interface with input validation.

## How to Run
1. Run `schema.sql` in MySQL Workbench or MySQL CLI to create `library_db` and tables.
2. Update `USER` and `PASSWORD` in `src/DBConnection.java`.
3. Compile and run with MySQL Connector/J on your classpath:
   ```bash
   javac -cp ".;mysql-connector-j.jar" src/*.java
   java -cp ".;src;mysql-connector-j.jar" Main
   ```
