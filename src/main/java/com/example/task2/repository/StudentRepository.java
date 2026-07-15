package com.example.task2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.task2.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByGradeIgnoreCase(String grade);

    List<Student> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName,
            String lastName);

    boolean existsByEmailIgnoreCase(String email);
}
