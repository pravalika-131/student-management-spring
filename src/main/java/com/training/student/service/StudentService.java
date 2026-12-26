package com.training.student.service;

import com.training.student.model.Student;
import java.util.List;

/**
 * Service interface defining business operations for managing students.
 * Handles input validation and coordinates calls to StudentRepository.
 */
public interface StudentService {

    /**
     * Validates and registers a new student.
     */
    Student registerStudent(Student student);

    /**
     * Returns all registered students.
     */
    List<Student> getAllStudents();

    /**
     * Returns the student with the given ID.
     *
     * @throws IllegalArgumentException if id &lt;= 0
     * @throws java.util.NoSuchElementException if no student exists with that ID
     */
    Student getStudentById(int id);

    /**
     * Searches students by name, email, or course.
     */
    List<Student> searchStudents(String keyword);

    /**
     * Validates and updates an existing student record.
     *
     * @throws IllegalArgumentException if input is invalid or email conflicts
     * @throws java.util.NoSuchElementException if the student ID does not exist
     */
    Student updateStudent(Student student);

    /**
     * Deletes the student with the given ID.
     *
     * @throws IllegalArgumentException if id &lt;= 0
     * @throws java.util.NoSuchElementException if no student exists with that ID
     */
    void deleteStudent(int id);
}
