package com.training.student.config;

import com.training.student.repository.InMemoryStudentRepository;
import com.training.student.repository.StudentRepository;
import com.training.student.service.StudentService;
import com.training.student.service.StudentServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Plain Spring Framework Java-based configuration (NO Spring Boot).
 *
 * How Spring IoC wires this application:
 * 1. @Configuration marks this class as a source of Spring bean definitions.
 * 2. @Bean registers each returned object inside the Spring ApplicationContext.
 * 3. When creating studentService(...), Spring automatically injects the
 *    StudentRepository bean as a method parameter (constructor injection).
 *
 * Comparison (Option B — not enabled here to avoid duplicate beans):
 * You can alternatively use @ComponentScan(basePackages = "com.training.student")
 * with @Repository on InMemoryStudentRepository and @Service on StudentServiceImpl.
 */
@Configuration
public class AppConfig {

    @Bean
    public StudentRepository studentRepository() {
        return new InMemoryStudentRepository();
    }

    @Bean
    public StudentService studentService(StudentRepository studentRepository) {
        return new StudentServiceImpl(studentRepository);
    }
}
