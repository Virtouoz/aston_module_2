package com.learn.service;

import com.learn.exception.StudentParseException;
import com.learn.model.Student;

import java.nio.file.Path;
import java.util.List;

public interface StudentService {
    List<Student> loadStudentsFromFile(Path filePath) throws StudentParseException;
    void performComplexStreamOperation(List<Student> students);
}