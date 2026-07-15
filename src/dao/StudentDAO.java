package dao;

import model.Student;
import util.DatabaseConnectionManager;
import util.InputValidator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class StudentDAO {
    private static final Logger logger = Logger.getLogger(StudentDAO.class.getName());
    
    // SQL queries using PreparedStatement to prevent SQL injection
    private static final String INSERT_STUDENT = 
        "INSERT INTO students (first_name, last_name, email, phone_number, date_of_birth, address, department, gpa) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_ALL_STUDENTS = 
        "SELECT id, first_name, last_name, email, phone_number, date_of_birth, address, department, gpa " +
        "FROM students ORDER BY last_name, first_name";
    
    private static final String SELECT_STUDENT_BY_ID = 
        "SELECT id, first_name, last_name, email, phone_number, date_of_birth, address, department, gpa " +
        "FROM students WHERE id = ?";
    
    private static final String SELECT_STUDENTS_BY_DEPARTMENT = 
        "SELECT id, first_name, last_name, email, phone_number, date_of_birth, address, department, gpa " +
        "FROM students WHERE department = ? ORDER BY last_name, first_name";
    
    private static final String UPDATE_STUDENT = 
        "UPDATE students SET first_name = ?, last_name = ?, email = ?, phone_number = ?, " +
        "date_of_birth = ?, address = ?, department = ?, gpa = ? WHERE id = ?";
    
    private static final String DELETE_STUDENT = "DELETE FROM students WHERE id = ?";
    
    private static final String SEARCH_STUDENTS = 
        "SELECT id, first_name, last_name, email, phone_number, date_of_birth, address, department, gpa " +
        "FROM students WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? ORDER BY last_name, first_name";
    
    public boolean createStudent(Student student) {
        if (!InputValidator.isValidStudent(student)) {
            logger.warning("Invalid student data provided for creation");
            return false;
        }
        
        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_STUDENT, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setString(1, InputValidator.sanitizeString(student.getFirstName()));
            statement.setString(2, InputValidator.sanitizeString(student.getLastName()));
            statement.setString(3, InputValidator.sanitizeString(student.getEmail()));
            statement.setString(4, InputValidator.sanitizeString(student.getPhoneNumber()));
            statement.setDate(5, Date.valueOf(student.getDateOfBirth()));
            statement.setString(6, InputValidator.sanitizeString(student.getAddress()));
            statement.setString(7, InputValidator.sanitizeString(student.getDepartment()));
            statement.setDouble(8, student.getGpa());
            
            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        student.setId(generatedKeys.getInt(1));
                        logger.info("Student created successfully with ID: " + student.getId());
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            logger.severe("Error creating student: " + e.getMessage());
            throw new RuntimeException("Failed to create student", e);
        }
        return false;
    }
    
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        
        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_STUDENTS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                students.add(mapResultSetToStudent(resultSet));
            }
            
            logger.info("Retrieved " + students.size() + " students from database");
            
        } catch (SQLException e) {
            logger.severe("Error retrieving all students: " + e.getMessage());
            throw new RuntimeException("Failed to retrieve students", e);
        }
        
        return students;
    }
    
    public Student getStudentById(int id) {
        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_STUDENT_BY_ID)) {
            
            statement.setInt(1, id);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Student student = mapResultSetToStudent(resultSet);
                    logger.info("Retrieved student with ID: " + id);
                    return student;
                }
            }
            
        } catch (SQLException e) {
            logger.severe("Error retrieving student by ID " + id + ": " + e.getMessage());
            throw new RuntimeException("Failed to retrieve student", e);
        }
        
        return null;
    }
    
    public List<Student> getStudentsByDepartment(String department) {
        List<Student> students = new ArrayList<>();
        
        if (department == null || department.trim().isEmpty()) {
            logger.warning("Invalid department provided for search");
            return students;
        }
        
        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_STUDENTS_BY_DEPARTMENT)) {
            
            statement.setString(1, InputValidator.sanitizeString(department));
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    students.add(mapResultSetToStudent(resultSet));
                }
            }
            
            logger.info("Retrieved " + students.size() + " students from department: " + department);
            
        } catch (SQLException e) {
            logger.severe("Error retrieving students by department " + department + ": " + e.getMessage());
            throw new RuntimeException("Failed to retrieve students by department", e);
        }
        
        return students;
    }
    
    public boolean updateStudent(Student student) {
        if (!InputValidator.isValidStudent(student) || student.getId() <= 0) {
            logger.warning("Invalid student data provided for update");
            return false;
        }
        
        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_STUDENT)) {
            
            statement.setString(1, InputValidator.sanitizeString(student.getFirstName()));
            statement.setString(2, InputValidator.sanitizeString(student.getLastName()));
            statement.setString(3, InputValidator.sanitizeString(student.getEmail()));
            statement.setString(4, InputValidator.sanitizeString(student.getPhoneNumber()));
            statement.setDate(5, Date.valueOf(student.getDateOfBirth()));
            statement.setString(6, InputValidator.sanitizeString(student.getAddress()));
            statement.setString(7, InputValidator.sanitizeString(student.getDepartment()));
            statement.setDouble(8, student.getGpa());
            statement.setInt(9, student.getId());
            
            int rowsAffected = statement.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("Student updated successfully with ID: " + student.getId());
            } else {
                logger.warning("No student found with ID: " + student.getId());
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.severe("Error updating student: " + e.getMessage());
            throw new RuntimeException("Failed to update student", e);
        }
    }
    
    public boolean deleteStudent(int id) {
        if (id <= 0) {
            logger.warning("Invalid student ID provided for deletion");
            return false;
        }
        
        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_STUDENT)) {
            
            statement.setInt(1, id);
            
            int rowsAffected = statement.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("Student deleted successfully with ID: " + id);
            } else {
                logger.warning("No student found with ID: " + id);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.severe("Error deleting student: " + e.getMessage());
            throw new RuntimeException("Failed to delete student", e);
        }
    }
    
    public List<Student> searchStudents(String searchTerm) {
        List<Student> students = new ArrayList<>();
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            logger.warning("Empty search term provided");
            return students;
        }
        
        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(SEARCH_STUDENTS)) {
            
            String searchPattern = "%" + InputValidator.sanitizeString(searchTerm) + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    students.add(mapResultSetToStudent(resultSet));
                }
            }
            
            logger.info("Found " + students.size() + " students matching search term: " + searchTerm);
            
        } catch (SQLException e) {
            logger.severe("Error searching students: " + e.getMessage());
            throw new RuntimeException("Failed to search students", e);
        }
        
        return students;
    }
    
    private Student mapResultSetToStudent(ResultSet resultSet) throws SQLException {
        Student student = new Student();
        student.setId(resultSet.getInt("id"));
        student.setFirstName(resultSet.getString("first_name"));
        student.setLastName(resultSet.getString("last_name"));
        student.setEmail(resultSet.getString("email"));
        student.setPhoneNumber(resultSet.getString("phone_number"));
        
        Date dateOfBirth = resultSet.getDate("date_of_birth");
        if (dateOfBirth != null) {
            student.setDateOfBirth(dateOfBirth.toLocalDate());
        }
        
        student.setAddress(resultSet.getString("address"));
        student.setDepartment(resultSet.getString("department"));
        student.setGpa(resultSet.getDouble("gpa"));
        
        return student;
    }
}
