package com.training.student.service;

import com.training.student.model.Student;
import com.training.student.repository.StudentRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.regex.Pattern;

/**
 * Implementation of StudentService containing validation and business rules.
 *
 * Notice how this class depends ONLY on the StudentRepository interface
 * and receives its dependency through constructor injection instead of
 * creating it manually with "new InMemoryStudentRepository()".
 */
public class StudentServiceImpl implements StudentService {

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_COURSE_LENGTH = 100;
    private static final int MIN_AGE = 16;
    private static final int MAX_AGE = 100;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final StudentRepository studentRepository;

    /**
     * Constructor-based Dependency Injection.
     * Spring automatically passes the configured StudentRepository bean here.
     */
    public StudentServiceImpl(StudentRepository studentRepository) {
        if (studentRepository == null) {
            throw new IllegalArgumentException("StudentRepository must not be null.");
        }
        this.studentRepository = studentRepository;
    }

    @Override
    public Student registerStudent(Student student) {
        Student cleaned = validateAndNormalize(student, null);

        if (studentRepository.existsByEmail(cleaned.getEmail(), null)) {
            throw new IllegalArgumentException(
                    "A student with email '" + cleaned.getEmail() + "' is already registered.");
        }

        return studentRepository.save(cleaned);
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Override
    public Student getStudentById(int id) {
        validatePositiveId(id);
        return studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Student with ID " + id + " was not found."));
    }

    @Override
    public List<Student> searchStudents(String keyword) {
        return studentRepository.search(keyword);
    }

    @Override
    public Student updateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student details must not be null.");
        }
        validatePositiveId(student.getId());

        // Confirm the student exists before validating uniqueness/updating
        if (!studentRepository.findById(student.getId()).isPresent()) {
            throw new NoSuchElementException(
                    "Cannot update: student with ID " + student.getId() + " was not found.");
        }

        Student cleaned = validateAndNormalize(student, student.getId());

        if (studentRepository.existsByEmail(cleaned.getEmail(), cleaned.getId())) {
            throw new IllegalArgumentException(
                    "Another student is already using email '" + cleaned.getEmail() + "'.");
        }

        boolean updated = studentRepository.update(cleaned);
        if (!updated) {
            throw new NoSuchElementException(
                    "Cannot update: student with ID " + cleaned.getId() + " was not found.");
        }
        return cleaned;
    }

    @Override
    public void deleteStudent(int id) {
        validatePositiveId(id);
        boolean deleted = studentRepository.deleteById(id);
        if (!deleted) {
            throw new NoSuchElementException(
                    "Cannot delete: student with ID " + id + " was not found.");
        }
    }

    private void validatePositiveId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be a positive number.");
        }
    }

    private Student validateAndNormalize(Student student, Integer idForUpdate) {
        if (student == null) {
            throw new IllegalArgumentException("Student details must not be null.");
        }

        String fullName = trimOrEmpty(student.getFullName());
        if (fullName.length() < MIN_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Full name is required and must be at least " + MIN_NAME_LENGTH + " characters.");
        }
        if (fullName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Full name must not exceed " + MAX_NAME_LENGTH + " characters.");
        }

        String email = trimOrEmpty(student.getEmail()).toLowerCase();
        if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(
                    "A valid email address is required (e.g., name@example.com).");
        }

        String course = trimOrEmpty(student.getCourse());
        if (course.isEmpty()) {
            throw new IllegalArgumentException("Course is required.");
        }
        if (course.length() > MAX_COURSE_LENGTH) {
            throw new IllegalArgumentException(
                    "Course name must not exceed " + MAX_COURSE_LENGTH + " characters.");
        }

        int age = student.getAge();
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "Age must be between " + MIN_AGE + " and " + MAX_AGE + ".");
        }

        int targetId = idForUpdate != null ? idForUpdate : 0;
        return new Student(targetId, fullName, email, course, age);
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
