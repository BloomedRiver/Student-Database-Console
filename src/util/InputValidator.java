package util;

import java.util.regex.Pattern;
import java.util.logging.Logger;
import model.Student;

public class InputValidator {
    private static final Logger logger = Logger.getLogger(InputValidator.class.getName());
    
    // Regex patterns for validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[+]?[0-9]{10,15}$"
    );
    
    private static final Pattern NAME_PATTERN = Pattern.compile(
        "^[a-zA-Z\\s]{2,50}$"
    );
    
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            logger.warning("Email validation failed: null or empty email");
            return false;
        }
        boolean isValid = EMAIL_PATTERN.matcher(email.trim()).matches();
        if (!isValid) {
            logger.warning("Email validation failed: invalid email format - " + email);
        }
        return isValid;
    }
    
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            logger.warning("Phone validation failed: null or empty phone number");
            return false;
        }
        // Remove spaces and dashes for validation
        String cleanPhone = phoneNumber.replaceAll("[\\s-]", "");
        boolean isValid = PHONE_PATTERN.matcher(cleanPhone).matches();
        if (!isValid) {
            logger.warning("Phone validation failed: invalid phone format - " + phoneNumber);
        }
        return isValid;
    }
    
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            logger.warning("Name validation failed: null or empty name");
            return false;
        }
        boolean isValid = NAME_PATTERN.matcher(name.trim()).matches();
        if (!isValid) {
            logger.warning("Name validation failed: invalid name format - " + name);
        }
        return isValid;
    }
    
    public static boolean isValidGPA(double gpa) {
        boolean isValid = gpa >= 0.0 && gpa <= 4.0;
        if (!isValid) {
            logger.warning("GPA validation failed: GPA out of range - " + gpa);
        }
        return isValid;
    }
    
    public static String sanitizeString(String input) {
        if (input == null) return null;
        // Remove potential SQL injection characters and trim whitespace
        return input.trim()
                   .replaceAll("['\";]", "")
                   .replaceAll("--", "")
                   .replaceAll("/\\*.*?\\*/", "");
    }
    
    public static boolean isValidStudent(Student student) {
        if (student == null) {
            logger.warning("Student validation failed: student is null");
            return false;
        }
        
        return isValidName(student.getFirstName()) &&
               isValidName(student.getLastName()) &&
               isValidEmail(student.getEmail()) &&
               isValidPhoneNumber(student.getPhoneNumber()) &&
               isValidGPA(student.getGpa()) &&
               student.getDateOfBirth() != null;
    }
}
