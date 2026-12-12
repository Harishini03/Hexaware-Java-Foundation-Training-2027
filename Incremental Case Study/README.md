# WorkHub – Employee and HR Management System

This is my incremental case study from the Hexaware Java Foundation training. I built WorkHub as a console-based application to practise Java concepts by using them in a small HR management scenario.

## What the application covers

WorkHub is designed to manage common employee-related activities:

- Employee, department and plant details
- Leave requests and approval
- Employee timesheets and overtime
- Performance reviews
- Payroll calculations in the domain model
- HR reports based on the available records

The application uses Java for the business logic and MySQL for storing the records. JDBC is used for database operations.

## Concepts I worked on

- Object-oriented programming: encapsulation, inheritance, composition and runtime polymorphism
- Service interfaces and implementation classes
- CRUD operations using JDBC and parameterized SQL queries
- Input validation and custom exception handling
- Collection-based report generation
- Basic concurrency examples for independent HR tasks
- JUnit 5 and Mockito were part of the planned testing work; test source files were not present in the ZIP used for this upload.

## Project structure

```
WorkHub/
├── src/
│   ├── dao/         # Service interfaces, JDBC implementations and reports
│   ├── entity/      # Employee and HR domain classes
│   ├── exception/   # Custom exceptions
│   ├── main/        # Console menu and application entry point
│   └── util/        # Database connection and validation helpers
├── Incremental Case Study/
│   ├── Incremental.sql
│   └── ER_diagram.png
├── db.properties.example
└── README.md
```

## Tools and technologies

- Java
- MySQL
- JDBC
- Eclipse IDE
- MySQL Workbench

## Setting up the project

1. Create the `WorkHubDB` database in MySQL Workbench and run the SQL script in the database folder.
2. Import the WorkHub project into Eclipse.
3. Add the MySQL Connector/J JAR to the project's Java Build Path.
4. Copy `db.properties.example` to `db.properties`.
5. Enter your own MySQL username and password in the local `db.properties` file.
6. Run `main.MainModule` as a Java Application.

Do not commit your personal `db.properties` file. It contains local database credentials and is excluded through `.gitignore`.

## Note on the database script

The SQL file included with the original project ZIP creates the Plant, Department, Employee and LeaveRequest tables. The Java project also contains Timesheet and PerformanceReview services, so make sure those two tables are present in your local database before testing those menu options.

## Current status

This repository entry documents the case study and its setup. The original ZIP also contained compiled Eclipse output and a machine-specific Connector/J path; those generated/local files should not be committed. The project should be run and checked with your own MySQL configuration before treating the database integration as verified.
