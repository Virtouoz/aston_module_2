package com.learn.service.impl;

import com.learn.model.Book;
import com.learn.model.Student;
import com.learn.service.StudentService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

public class StudentServiceImpl implements StudentService {

    Logger logger = Logger.getLogger(StudentServiceImpl.class.getName());

    @Override
    public List<Student> loadStudentsFromFile(Path filePath) {
        Objects.requireNonNull(filePath, "filePath не может быть null");

        List<List<String>> blocks = new ArrayList<>();
        blocks.add(new ArrayList<>()); // первый блок

        try (var lines = Files.lines(filePath)) {
            lines.forEach(line -> {
                if (line.trim().isEmpty()) {
                    if (!blocks.getLast().isEmpty()) {
                        blocks.add(new ArrayList<>());
                    }
                } else {
                    blocks.getLast().add(line);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения файла: " + filePath, e);
        }

        // Убираем последний пустой блок, если он есть
        if (!blocks.isEmpty() && blocks.getLast().isEmpty()) {
            blocks.removeLast();
        }

        return blocks.stream()
                .filter(block -> !block.isEmpty())
                .map(this::parseStudentBlock)
                .toList();
    }

    private Student parseStudentBlock(List<String> lines) {
        String name = lines.getFirst().trim();
        List<Book> books = lines.stream()
                .skip(1)
                .filter(s -> !s.isBlank())
                .map(this::parseBook)
                .toList();

        if (books.size() < 5) {
            throw new IllegalArgumentException("У студента " + name + " менее 5 книг!");
        }

        Student student = new Student();
        student.setName(name);
        student.setBooks(books);
        return student;
    }

    private Book parseBook(String line) {
        String[] parts = line.split(";");
        if (parts.length != 4) throw new IllegalArgumentException("Неверный формат книги: " + line);
        Book book = new Book();
        book.setTitle(parts[0].trim());
        book.setAuthor(parts[1].trim());
        book.setPages(Integer.parseInt(parts[2].trim()));
        book.setYear(Integer.parseInt(parts[3].trim()));
        return book;
    }

    @Override
    public void performComplexStreamOperation(List<Student> students) {
//        Remove this use of "Stream.peek". !!!
//        logger.info("=== Список студентов ===");
//        students.forEach(student -> logger.info(String.format("{%s}", student)));

        students.stream()
                .peek(System.out::println)
                .flatMap(student -> student.getBooks().stream())
                .sorted(Comparator.comparingInt(Book::getPages)) // по страницам
                .distinct()
                .filter(book -> book.getYear() > 2000)
                .limit(3)
                .map(Book::getYear)
                .findFirst()
                .ifPresentOrElse(
                        year -> logger.info("Год выпуска одной из найденных книг: " + year),
                        () -> logger.info("Книги, удовлетворяющие условиям, отсутствуют")
                );
    }
}
