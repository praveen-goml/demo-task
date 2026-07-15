package com.example.task2.service;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.task2.dto.StudentRequest;
import com.example.task2.dto.StudentResponse;
import com.example.task2.exception.DuplicateStudentException;
import com.example.task2.exception.StudentNotFoundException;
import com.example.task2.model.Student;
import com.example.task2.repository.StudentRepository;

@Service
@Transactional
public class StudentServiceImpl  {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }


    public StudentResponse createStudent(StudentRequest request) {
        if (studentRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateStudentException("Student with email " + request.email() + " already exists");
        }

        Student student = new Student();
        applyRequest(student, request);
        Student saved = studentRepository.save(student);
        return toResponse(saved);
    }


    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return toResponse(findStudent(id));
    }


    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }


    @Transactional(readOnly = true)
    public List<StudentResponse> getStudentsByGrade(String grade) {
        return studentRepository.findByGradeIgnoreCase(grade).stream().map(this::toResponse).toList();
    }


    @Transactional(readOnly = true)
    public List<StudentResponse> searchStudentsByName(String name) {
        return studentRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name)
                .stream().map(this::toResponse).toList();
    }


    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudent(id);
        if (!student.getEmail().equalsIgnoreCase(request.email())
                && studentRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateStudentException("Student with email " + request.email() + " already exists");
        }

        applyRequest(student, request);
        return toResponse(studentRepository.save(student));
    }


    public void deleteStudent(Long id) {
        Student student = findStudent(id);
        studentRepository.delete(student);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id " + id));
    }

    private void applyRequest(Student student, StudentRequest request) {
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        student.setAge(request.age());
        student.setGrade(request.grade());
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(student.getId(), student.getFirstName(), student.getLastName(), student.getEmail(),
                student.getAge(), student.getGrade());
    }
}
