# Personal Expense Tracker

A Java-based personal finance management web application
developed as an MCA academic project.

## Features

- User registration and authentication
- Personal finance dashboard
- Expense and income management
- Loan management
- Category management
- Transaction history
- Financial reports
- User profile and settings
- Session-based authentication
- Input validation and exception handling

## Technology Stack

- Java 21
- Jakarta Servlets 6.0
- JavaServer Pages (JSP)
- Apache Tomcat 10.1
- HTML, CSS and JavaScript
- Jackson JSON Library
- Spring Security Crypto
- Apache Maven

## Data Storage

The application uses persistent JSON file storage
with thread-safe operations and atomic file persistence.

MySQL is not required.

Private user accounts and financial records are
excluded from this repository.

## Prerequisites

- JDK 21
- Apache Maven
- Apache Tomcat 10.1
- Modern web browser

## Build and Deployment

From the project directory:

    cd "back end"
    mvn clean package

The generated WAR file is:

    target/expense-tracker.war

Copy the WAR file to the webapps directory of
your Apache Tomcat installation.

Configure the data directory before starting Tomcat:

    export EXPENSE_TRACKER_DATA_DIR="$PWD/data"

Start Tomcat and open:

    http://localhost:8080/expense-tracker/

For a fresh installation, register a new user account.
The required JSON files are created automatically.

## Java Concepts Implemented

- Object-oriented programming
- Inheritance and polymorphism
- Encapsulation
- Exception handling
- Packages and collections
- Servlet GET and POST methods
- HTTP sessions
- Authentication filters
- JSON serialization and deserialization
- Repository design pattern
- File handling

## Author

Anand Krishna V H

MCA - Java and Web Programming Project

## Project Status

Academic project intended for local demonstration
and educational purposes.
