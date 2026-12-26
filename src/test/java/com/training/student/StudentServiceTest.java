package com.training.student;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.training.student.config.AppConfig;
import com.training.student.model.Student;
import com.training.student.service.StudentService;
import com.training.student.service.StudentServiceImpl;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class StudentServiceTest {

    private AnnotationConfigApplicationContext context;
    private StudentService studentService;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(AppConfig.class);
        studentService = context.getBean(StudentService.class);
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void springContainerProvidesStudentServiceBean() {
        assertTrue(context.containsBean("studentRepository"));
        assertTrue(context.containsBean("studentService"));
        assertInstanceOf(StudentServiceImpl.class, studentService);
    }

    @Test
    void registerAndFindStudentById() {
        Student saved = studentService.registerStudent(
                new Student("Rahul Sharma", "Rahul.Sharma@Example.com", "Java", 22));

        assertNotNull(saved);
        assertEquals(1, saved.getId());
        assertEquals("rahul.sharma@example.com", saved.getEmail());

        Student found = studentService.getStudentById(saved.getId());
        assertEquals("Rahul Sharma", found.getFullName());
        assertEquals("Java", found.getCourse());
        assertEquals(22, found.getAge());
    }

    @Test
    void getMissingStudentThrowsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> studentService.getStudentById(999));
    }

    @Test
    void searchMatchesNameEmailAndCourse() {
        studentService.registerStudent(new Student("Rahul Sharma", "rahul@example.com", "Java", 22));
        studentService.registerStudent(new Student("Priya Nair", "priya@example.com", "Angular", 21));

        List<Student> byName = studentService.searchStudents("priya");
        List<Student> byEmail = studentService.searchStudents("rahul@");
        List<Student> byCourse = studentService.searchStudents("JAVA");

        assertEquals(1, byName.size());
        assertEquals(1, byEmail.size());
        assertEquals(1, byCourse.size());
    }

    @Test
    void updateModifiesOnlySelectedStudent() {
        Student s1 = studentService.registerStudent(new Student("Rahul Sharma", "rahul@example.com", "Java", 22));
        Student s2 = studentService.registerStudent(new Student("Priya Nair", "priya@example.com", "Angular", 21));

        Student updated = studentService.updateStudent(
                new Student(s1.getId(), "Rahul S.", "rahul@example.com", "Spring Framework", 23));

        assertEquals("Rahul S.", updated.getFullName());
        assertEquals("Spring Framework", studentService.getStudentById(s1.getId()).getCourse());
        assertEquals("Angular", studentService.getStudentById(s2.getId()).getCourse());
    }

    @Test
    void deleteRemovesOnlySelectedStudent() {
        Student s1 = studentService.registerStudent(new Student("Rahul Sharma", "rahul@example.com", "Java", 22));
        Student s2 = studentService.registerStudent(new Student("Priya Nair", "priya@example.com", "Angular", 21));

        studentService.deleteStudent(s1.getId());

        assertEquals(1, studentService.getAllStudents().size());
        assertEquals(s2.getId(), studentService.getAllStudents().get(0).getId());
        assertThrows(NoSuchElementException.class, () -> studentService.deleteStudent(s1.getId()));
    }

    @Test
    void rejectsInvalidInputsAndDuplicateEmails() {
        studentService.registerStudent(new Student("Rahul Sharma", "rahul@example.com", "Java", 22));

        assertThrows(IllegalArgumentException.class,
                () -> studentService.registerStudent(new Student("A", "a@example.com", "Java", 20)));
        assertThrows(IllegalArgumentException.class,
                () -> studentService.registerStudent(new Student("Valid Name", "bad-email", "Java", 20)));
        assertThrows(IllegalArgumentException.class,
                () -> studentService.registerStudent(new Student("Valid Name", "v@example.com", "   ", 20)));
        assertThrows(IllegalArgumentException.class,
                () -> studentService.registerStudent(new Student("Valid Name", "v@example.com", "Java", 15)));
        assertThrows(IllegalArgumentException.class,
                () -> studentService.registerStudent(new Student("Valid Name", "v@example.com", "Java", 101)));
        assertThrows(IllegalArgumentException.class,
                () -> studentService.registerStudent(new Student("Other Name", "RAHUL@example.com", "Python", 25)));
    }
}
