package com.training.student.repository;

import com.training.student.model.Student;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ArrayList-backed in-memory implementation of StudentRepository.
 * Returns defensive copies of Student objects so callers cannot accidentally
 * modify stored data without going through update().
 */
public class InMemoryStudentRepository implements StudentRepository {

    private final List<Student> students = new ArrayList<>();
    private int nextId = 1;

    @Override
    public Student save(Student student) {
        int assignedId = student.getId() > 0 ? student.getId() : nextId++;
        if (assignedId >= nextId) {
            nextId = assignedId + 1;
        }

        Student stored = new Student(
                assignedId,
                student.getFullName(),
                student.getEmail(),
                student.getCourse(),
                student.getAge()
        );
        students.add(stored);
        return copyOf(stored);
    }

    @Override
    public List<Student> findAll() {
        List<Student> result = new ArrayList<>();
        for (Student student : students) {
            result.add(copyOf(student));
        }
        return result;
    }

    @Override
    public Optional<Student> findById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return Optional.of(copyOf(student));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Student> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }

        String term = keyword.trim().toLowerCase();
        List<Student> matches = new ArrayList<>();
        for (Student student : students) {
            if (containsIgnoreCase(student.getFullName(), term)
                    || containsIgnoreCase(student.getEmail(), term)
                    || containsIgnoreCase(student.getCourse(), term)) {
                matches.add(copyOf(student));
            }
        }
        return matches;
    }

    @Override
    public boolean update(Student updatedStudent) {
        for (Student existing : students) {
            if (existing.getId() == updatedStudent.getId()) {
                // Update only the matching student's fields
                existing.setFullName(updatedStudent.getFullName());
                existing.setEmail(updatedStudent.getEmail());
                existing.setCourse(updatedStudent.getCourse());
                existing.setAge(updatedStudent.getAge());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean deleteById(int id) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == id) {
                students.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean existsByEmail(String email, Integer excludeId) {
        if (email == null) {
            return false;
        }
        String normalized = email.trim().toLowerCase();
        for (Student student : students) {
            boolean sameStudent = excludeId != null && student.getId() == excludeId;
            if (!sameStudent && student.getEmail() != null
                    && student.getEmail().trim().toLowerCase().equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsIgnoreCase(String value, String lowerTerm) {
        return value != null && value.toLowerCase().contains(lowerTerm);
    }

    private Student copyOf(Student source) {
        return new Student(
                source.getId(),
                source.getFullName(),
                source.getEmail(),
                source.getCourse(),
                source.getAge()
        );
    }
}
