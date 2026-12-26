# Student Management System — Assignment 2 (Plain Spring Framework)

Java + Maven console application demonstrating **Plain Spring Framework** (IoC Container, Java-based `@Configuration` / `@Bean`, and Constructor Dependency Injection) **without Spring Boot**.

## Architecture

```text
Main
  │  (gets bean from AnnotationConfigApplicationContext)
  ▼
StudentService (interface) ◄── StudentServiceImpl (validation & business logic)
  │  (constructor injection via AppConfig)
  ▼
StudentRepository (interface) ◄── InMemoryStudentRepository (ArrayList storage)
```

## Folder Structure

```text
student-management-spring/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/java/com/training/student/
    │   ├── Main.java
    │   ├── config/AppConfig.java
    │   ├── model/Student.java
    │   ├── repository/
    │   │   ├── StudentRepository.java
    │   │   └── InMemoryStudentRepository.java
    │   └── service/
    │       ├── StudentService.java
    │       └── StudentServiceImpl.java
    └── test/java/com/training/student/
        └── StudentServiceTest.java
```

## Requirements

- JDK 11+ (uses Spring Framework `5.3.39`, compatible with Java 11+)
- Apache Maven 3.6+

## Commands

```bash
cd student-management-spring
mvn test
mvn exec:java
```

To compile and package without running:

```bash
mvn clean package
```

## Running in VS Code / IntelliJ

- **IntelliJ IDEA:** Open the `student-management-spring` folder → wait for Maven import → open `Main.java` → click the green **Run** icon next to `main`.
- **VS Code:** Open the folder with the *Extension Pack for Java* installed → wait for Maven project load → open `Main.java` → click **Run**.

## Acceptance Criteria

- [x] Plain Java + Maven project (no Spring Boot dependencies or annotations)
- [x] Separated `model`, `repository`, `service`, and `config` packages
- [x] Service depends on `StudentRepository` interface
- [x] Java configuration with `@Configuration` and `@Bean`
- [x] Constructor-based dependency injection
- [x] `Main` obtains `StudentService` from `AnnotationConfigApplicationContext`
- [x] Add, list, find, search, update, delete, and invalid input handling demonstrated
- [x] JUnit 5 unit tests covering IoC wiring, CRUD, and validation
