import util.DatabaseConnectionManager;
import dao.StudentDAO;
import model.Student;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

public class ConnectJDBC {
    private static final Logger logger = Logger.getLogger(ConnectJDBC.class.getName());
    
    public static void main(String[] args) {
        try {
            // Test database connection
            DatabaseConnectionManager.getConnection();
            logger.info("Database connection test successful!");
            
            // Initialize DAO
            StudentDAO studentDAO = new StudentDAO();
            
            // Test CRUD operations
            testStudentOperations(studentDAO);
            
        } catch (Exception e) {
            logger.severe("Application error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void testStudentOperations(StudentDAO studentDAO) {
        try {
            // Test creating a new student
            Student newStudent = new Student(
                "Test", "Student", "test.student@email.com", "1234567890",
                LocalDate.of(2000, 1, 1), "123 Test St", "Computer Science", 3.5
            );
            
            boolean created = studentDAO.createStudent(newStudent);
            logger.info("Student creation test: " + (created ? "PASSED" : "FAILED"));
            
            // Test retrieving all students
            List<Student> allStudents = studentDAO.getAllStudents();
            logger.info("Retrieved " + allStudents.size() + " students");
            
            // Test searching students
            List<Student> searchResults = studentDAO.searchStudents("Test");
            logger.info("Search test returned " + searchResults.size() + " results");
            
            // Test retrieving students by department
            List<Student> csStudents = studentDAO.getStudentsByDepartment("Computer Science");
            logger.info("Found " + csStudents.size() + " Computer Science students");
            
        } catch (Exception e) {
            logger.severe("Error during student operations test: " + e.getMessage());
        }
    }
}
