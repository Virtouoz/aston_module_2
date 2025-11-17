package com.learn.service;

import com.learn.model.Student;

import java.nio.file.Path;
import java.util.List;

public interface StudentService {
    List<Student> loadStudentsFromFile(Path filePath);
    void performComplexStreamOperation(List<Student> students);
}