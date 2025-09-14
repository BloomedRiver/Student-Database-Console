# Student Database Management System

A secure Java application for managing student information with MySQL database integration.

## Features

- ✅ **Secure Database Operations**: Uses PreparedStatement to prevent SQL injection
- ✅ **Input Validation**: Comprehensive validation for all user inputs
- ✅ **Configuration Management**: Database credentials stored in properties file
- ✅ **Resource Management**: Proper connection handling with try-with-resources
- ✅ **Error Handling**: Specific exception handling with logging
- ✅ **CRUD Operations**: Create, Read, Update, Delete student records
- ✅ **Search Functionality**: Search students by name or email
- ✅ **Department Filtering**: View students by department
- ✅ **Data Integrity**: Database constraints and validation

## Security Improvements Made

### 1. **Removed Hardcoded Credentials**
- Database credentials moved to `src/config/database.properties`
- Configuration loaded at runtime
- Credentials no longer exposed in source code

### 2. **SQL Injection Prevention**
- All database queries use PreparedStatement
- Parameterized queries prevent SQL injection attacks
- Input sanitization for additional security

### 3. **Input Validation**
- Email format validation
- Phone number validation
- Name validation with length limits
- GPA range validation (0.0-4.0)
- Input sanitization to remove malicious characters

### 4. **Resource Management**
- Try-with-resources for automatic connection closing
- Proper exception handling
- No resource leaks

### 5. **Enhanced Error Handling**
- Specific exception types
- Detailed logging without exposing sensitive information
- Graceful error recovery

## Project Structure

```
src/
├── config/
│   └── database.properties      # Database configuration
├── dao/
│   └── StudentDAO.java          # Data Access Object
├── database/
│   └── schema.sql              # Database schema
├── model/
│   └── Student.java            # Student entity
├── util/
│   ├── DatabaseConnectionManager.java  # Connection management
│   └── InputValidator.java     # Input validation utilities
├── ConnectJDBC.java           # Database connection test
└── Main.java                  # Main application
```

## Prerequisites

- Java 8 or higher
- MySQL 5.7 or higher
- MySQL Connector/J (JDBC driver)

## Setup Instructions

### 1. Database Setup

1. Install MySQL server
2. Create a database user (or use root)
3. Run the schema script:
   ```sql
   mysql -u root -p < src/database/schema.sql
   ```

### 2. Configuration

1. Update `src/config/database.properties` with your database credentials:
   ```properties
   db.driver=com.mysql.cj.jdbc.Driver
   db.url=jdbc:mysql://localhost:3306/testdb
   db.username=your_username
   db.password=your_password
   ```

### 3. Dependencies

Add MySQL Connector/J to your classpath:
- Download from: https://dev.mysql.com/downloads/connector/j/
- Add the JAR file to your project classpath

### 4. Compilation and Execution

```bash
# Compile the project
javac -cp "path/to/mysql-connector.jar" src/*/*.java src/*.java

# Run the application
java -cp "src:path/to/mysql-connector.jar" Main

# Or test database connection
java -cp "src:path/to/mysql-connector.jar" ConnectJDBC
```

## Usage

The application provides a menu-driven interface with the following options:

1. **Add New Student**: Create a new student record
2. **View All Students**: Display all students in the database
3. **Search Students**: Search by name or email
4. **View Students by Department**: Filter students by department
5. **Update Student**: Modify existing student information
6. **Delete Student**: Remove a student record
7. **Exit**: Close the application

## Security Features

- **Input Sanitization**: Removes potentially dangerous characters
- **Parameterized Queries**: Prevents SQL injection
- **Validation**: Ensures data integrity
- **Logging**: Tracks operations without exposing sensitive data
- **Connection Security**: Proper connection management

## Database Schema

The `students` table includes:
- `id`: Auto-increment primary key
- `first_name`, `last_name`: Student names
- `email`: Unique email address
- `phone_number`: Contact number
- `date_of_birth`: Date of birth
- `address`: Student address
- `department`: Academic department
- `gpa`: Grade point average (0.0-4.0)
- `created_at`, `updated_at`: Timestamps

## Best Practices Implemented

1. **Separation of Concerns**: DAO pattern for data access
2. **Configuration Management**: External properties file
3. **Input Validation**: Comprehensive validation layer
4. **Error Handling**: Specific exception handling
5. **Logging**: Proper logging without information disclosure
6. **Resource Management**: Automatic resource cleanup
7. **Security**: SQL injection prevention and input sanitization

## Troubleshooting

### Common Issues

1. **Connection Failed**: Check database credentials and MySQL server status
2. **ClassNotFoundException**: Ensure MySQL Connector/J is in classpath
3. **SQLException**: Verify database schema is created correctly
4. **Validation Errors**: Check input format requirements

### Logs

The application uses Java logging. Check console output for detailed error messages and operation logs.

## Contributing

When making changes:
1. Maintain security practices
2. Add input validation for new features
3. Use PreparedStatement for database operations
4. Update tests and documentation
5. Follow the established project structure

