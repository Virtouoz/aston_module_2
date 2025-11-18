package com.learn;

import com.learn.model.Student;
import com.learn.service.StudentService;
import com.learn.service.impl.StudentServiceImpl;
import com.learn.util.DataGenerator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] ignoredArgs) {
        String filePath = "src/main/resources/students.txt";

        Path path = Paths.get(filePath);
        new DataGenerator(path).generateIfNeeded();

        StudentService studentService = new StudentServiceImpl();
        List<Student> students = studentService.loadStudentsFromFile(Paths.get(filePath));

        studentService.performComplexStreamOperation(students);

    }
}