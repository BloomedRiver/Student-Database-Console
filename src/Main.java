import dao.StudentDAO;
import model.Student;
import util.DatabaseConnectionManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());
    private static final Scanner scanner = new Scanner(System.in);
    private static StudentDAO studentDAO;
    
    public static void main(String[] args) {
        try {
            // Initialize database connection
            DatabaseConnectionManager.getConnection();
            logger.info("Database connection established successfully");
            
            // Initialize DAO
            studentDAO = new StudentDAO();
            
            // Start the application menu
            runApplication();
            
        } catch (Exception e) {
            logger.severe("Failed to start application: " + e.getMessage());
            System.err.println("Error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
    
    private static void runApplication() {
        boolean running = true;
        
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    searchStudents();
                    break;
                case 4:
                    viewStudentsByDepartment();
                    break;
                case 5:
                    updateStudent();
                    break;
                case 6:
                    deleteStudent();
                    break;
                case 7:
                    running = false;
                    System.out.println("Thank you for using Student Database App!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void displayMenu() {
        System.out.println("\n=== Student Database Management System ===");
        System.out.println("1. Add New Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Students");
        System.out.println("4. View Students by Department");
        System.out.println("5. Update Student");
        System.out.println("6. Delete Student");
        System.out.println("7. Exit");
        System.out.println("===========================================");
    }
    
    private static void addStudent() {
        System.out.println("\n--- Add New Student ---");
        
        String firstName = getStringInput("First Name: ");
        String lastName = getStringInput("Last Name: ");
        String email = getStringInput("Email: ");
        String phoneNumber = getStringInput("Phone Number: ");
        String address = getStringInput("Address: ");
        String department = getStringInput("Department: ");
        double gpa = getDoubleInput("GPA (0.0-4.0): ");
        
        System.out.print("Date of Birth (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate dateOfBirth;
        try {
            dateOfBirth = LocalDate.parse(dateStr);
        } catch (Exception e) {
            System.out.println("Invalid date format. Using current date.");
            dateOfBirth = LocalDate.now();
        }
        
        Student student = new Student(firstName, lastName, email, phoneNumber, dateOfBirth, address, department, gpa);
        
        boolean success = studentDAO.createStudent(student);
        if (success) {
            System.out.println("Student added successfully with ID: " + student.getId());
        } else {
            System.out.println("Failed to add student. Please check your input.");
        }
    }
    
    private static void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        List<Student> students = studentDAO.getAllStudents();
        
        if (students.isEmpty()) {
            System.out.println("No students found.");
        } else {
            for (Student student : students) {
                System.out.println(student);
                System.out.println("---");
            }
            System.out.println("Total students: " + students.size());
        }
    }
    
    private static void searchStudents() {
        System.out.println("\n--- Search Students ---");
        String searchTerm = getStringInput("Enter search term (name or email): ");
        
        List<Student> results = studentDAO.searchStudents(searchTerm);
        
        if (results.isEmpty()) {
            System.out.println("No students found matching: " + searchTerm);
        } else {
            System.out.println("Search results for: " + searchTerm);
            for (Student student : results) {
                System.out.println(student);
                System.out.println("---");
            }
            System.out.println("Found " + results.size() + " students");
        }
    }
    
    private static void viewStudentsByDepartment() {
        System.out.println("\n--- Students by Department ---");
        String department = getStringInput("Enter department name: ");
        
        List<Student> students = studentDAO.getStudentsByDepartment(department);
        
        if (students.isEmpty()) {
            System.out.println("No students found in department: " + department);
        } else {
            System.out.println("Students in " + department + " department:");
            for (Student student : students) {
                System.out.println(student);
                System.out.println("---");
            }
            System.out.println("Total students in " + department + ": " + students.size());
        }
    }
    
    private static void updateStudent() {
        System.out.println("\n--- Update Student ---");
        int id = getIntInput("Enter student ID to update: ");
        
        Student existingStudent = studentDAO.getStudentById(id);
        if (existingStudent == null) {
            System.out.println("Student with ID " + id + " not found.");
            return;
        }
        
        System.out.println("Current student information:");
        System.out.println(existingStudent);
        System.out.println("\nEnter new information (press Enter to keep current value):");
        
        String firstName = getStringInputWithDefault("First Name", existingStudent.getFirstName());
        String lastName = getStringInputWithDefault("Last Name", existingStudent.getLastName());
        String email = getStringInputWithDefault("Email", existingStudent.getEmail());
        String phoneNumber = getStringInputWithDefault("Phone Number", existingStudent.getPhoneNumber());
        String address = getStringInputWithDefault("Address", existingStudent.getAddress());
        String department = getStringInputWithDefault("Department", existingStudent.getDepartment());
        double gpa = getDoubleInputWithDefault("GPA", existingStudent.getGpa());
        
        existingStudent.setFirstName(firstName);
        existingStudent.setLastName(lastName);
        existingStudent.setEmail(email);
        existingStudent.setPhoneNumber(phoneNumber);
        existingStudent.setAddress(address);
        existingStudent.setDepartment(department);
        existingStudent.setGpa(gpa);
        
        boolean success = studentDAO.updateStudent(existingStudent);
        if (success) {
            System.out.println("Student updated successfully!");
        } else {
            System.out.println("Failed to update student.");
        }
    }
    
    private static void deleteStudent() {
        System.out.println("\n--- Delete Student ---");
        int id = getIntInput("Enter student ID to delete: ");
        
        Student student = studentDAO.getStudentById(id);
        if (student == null) {
            System.out.println("Student with ID " + id + " not found.");
            return;
        }
        
        System.out.println("Student to be deleted:");
        System.out.println(student);
        
        System.out.print("Are you sure you want to delete this student? (y/n): ");
        String confirmation = scanner.nextLine().trim().toLowerCase();
        
        if (confirmation.equals("y") || confirmation.equals("yes")) {
            boolean success = studentDAO.deleteStudent(id);
            if (success) {
                System.out.println("Student deleted successfully!");
            } else {
                System.out.println("Failed to delete student.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }
    
    // Helper methods for input
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private static String getStringInputWithDefault(String prompt, String defaultValue) {
        System.out.print(prompt + " [" + defaultValue + "]: ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }
    
    private static double getDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
    
    private static double getDoubleInputWithDefault(String prompt, double defaultValue) {
        while (true) {
            System.out.print(prompt + " [" + defaultValue + "]: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return defaultValue;
            }
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}