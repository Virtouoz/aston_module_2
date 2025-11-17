package com.learn;

import com.learn.model.Student;
import com.learn.service.StudentService;
import com.learn.service.impl.StudentServiceImpl;
import com.learn.util.DataGenerator;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String filePath = "src/main/resources/students.txt";

        DataGenerator dg = new DataGenerator(Paths.get(filePath));
        try {
            dg.generateIfNeeded();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        StudentService studentService = new StudentServiceImpl();
        List<Student> students = studentService.loadStudentsFromFile(Paths.get(filePath));

        studentService.performComplexStreamOperation(students);

    }
}