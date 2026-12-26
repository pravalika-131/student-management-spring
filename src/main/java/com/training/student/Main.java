package com.training.student;

import com.training.student.config.AppConfig;
import com.training.student.model.Student;
import com.training.student.service.StudentService;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Entry point demonstrating Plain Spring Framework IoC and CRUD operations
 * using AnnotationConfigApplicationContext (NO Spring Boot).
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Student Management System (Plain Spring Framework) ===");

        // 1. Start the Spring IoC container using Java-based configuration (AppConfig)
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            System.out.println("\n[IoC Container] Registered application beans:");
            System.out.println("  - studentRepository present: " + context.containsBean("studentRepository"));
            System.out.println("  - studentService present:    " + context.containsBean("studentService"));

            // 2. Obtain StudentService from the Spring container (no manual "new")
            StudentService service = context.getBean(StudentService.class);

            // 3. Register (Add) students
            System.out.println("\n--- Step 1: Registering Students ---");
            Student s1 = service.registerStudent(
                    new Student("Rahul Sharma", "rahul.sharma@example.com", "Java", 22));
            Student s2 = service.registerStudent(
                    new Student("Priya Nair", "priya.nair@example.com", "Angular", 21));
            Student s3 = service.registerStudent(
                    new Student("Arjun Patel", "arjun.patel@example.com", "Data Engineering", 24));

            System.out.println("Added: " + s1);
            System.out.println("Added: " + s2);
            System.out.println("Added: " + s3);

            // 4. View all students
            System.out.println("\n--- Step 2: All Registered Students ---");
            printStudents(service.getAllStudents());

            // 5. Find by existing ID and missing ID
            System.out.println("\n--- Step 3: Find Student by ID ---");
            Student found = service.getStudentById(s2.getId());
            System.out.println("Found ID " + s2.getId() + ": " + found);

            try {
                service.getStudentById(99);
            } catch (NoSuchElementException ex) {
                System.out.println("Handled missing ID 99: " + ex.getMessage());
            }

            // 6. Search students
            System.out.println("\n--- Step 4: Search Students (keyword: 'java') ---");
            printStudents(service.searchStudents("java"));

            // 7. Update one student
            System.out.println("\n--- Step 5: Update Student ID " + s1.getId() + " ---");
            Student updated = service.updateStudent(
                    new Student(s1.getId(), "Rahul Sharma", "rahul.sharma@example.com", "Spring Framework", 23));
            System.out.println("Updated: " + updated);
            printStudents(service.getAllStudents());

            // 8. Delete one student
            System.out.println("\n--- Step 6: Delete Student ID " + s3.getId() + " ---");
            service.deleteStudent(s3.getId());
            System.out.println("Deleted student ID " + s3.getId() + ".");
            System.out.println("Remaining students:");
            printStudents(service.getAllStudents());

            // 9. Demonstrate input validation
            System.out.println("\n--- Step 7: Validation Checks ---");
            tryRegister(service, new Student("A", "a@example.com", "Java", 20), "short name");
            tryRegister(service, new Student("Meera Joshi", "invalid-email", "Python", 22), "invalid email");
            tryRegister(service, new Student("Meera Joshi", "meera@example.com", "   ", 22), "blank course");
            tryRegister(service, new Student("Meera Joshi", "meera@example.com", "Python", 12), "age below 16");
            tryRegister(service, new Student("Duplicate Rahul", "rahul.sharma@example.com", "Java", 25), "duplicate email");

            System.out.println("\n=== Demo Completed Successfully ===");
        }
    }

    private static void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("  (No students found)");
            return;
        }
        for (Student student : students) {
            System.out.println("  " + student);
        }
    }

    private static void tryRegister(StudentService service, Student student, String label) {
        try {
            service.registerStudent(student);
            System.out.println("  [UNEXPECTED] Accepted " + label);
        } catch (IllegalArgumentException ex) {
            System.out.println("  Rejected (" + label + "): " + ex.getMessage());
        }
    }
}
