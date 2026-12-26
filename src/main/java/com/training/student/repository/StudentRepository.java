package com.training.student.repository;

import com.training.student.model.Student;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface defining data-access operations for Student records.
 * Depending on this interface allows swapping the storage mechanism
 * (e.g., ArrayList -> JDBC/JPA) without changing the Service layer.
 */
public interface StudentRepository {

    /**
     * Saves a student record. Auto-generates a unique ID if student.getId() &lt;= 0.
     *
     * @param student student to store
     * @return the saved student with its assigned ID
     */
    Student save(Student student);

    /**
     * Returns all stored students. Returns an empty list if no records exist.
     */
    List<Student> findAll();

    /**
     * Finds a student by ID.
     *
     * @param id student ID to look up
     * @return Optional containing the matching student, or Optional.empty() if not found
     */
    Optional<Student> findById(int id);

    /**
     * Searches students whose full name, email, or course contains the keyword (case-insensitive).
     *
     * @param keyword search term
     * @return list of matching students (empty list if none match)
     */
    List<Student> search(String keyword);

    /**
     * Updates an existing student matching student.getId().
     *
     * @param student updated student values (must contain existing ID)
     * @return true if the student was found and updated, false otherwise
     */
    boolean update(Student student);

    /**
     * Deletes the student matching the given ID.
     *
     * @param id ID of the student to remove
     * @return true if the student was found and deleted, false otherwise
     */
    boolean deleteById(int id);

    /**
     * Checks whether an email already exists among stored students (case-insensitive).
     *
     * @param email     email to check
     * @param excludeId optional student ID to ignore (used during updates)
     * @return true if another student already uses this email
     */
    boolean existsByEmail(String email, Integer excludeId);
}
