package com.learn.util;

import com.learn.model.Book;
import com.learn.model.Student;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DataGenerator {

    private static final Logger logger = Logger.getLogger(DataGenerator.class.getName());

    private Path filePath;

    public DataGenerator(Path filePath) {
        this.filePath = filePath;
    }

    public Path getFilePath() {
        return filePath;
    }

    public void setFilePath(Path filePath) {
        this.filePath = filePath;
    }

    public void generateIfNeeded() throws IOException {
        if (isFileValid()) {
            logger.info("Файл students.txt уже существует и полностью валиден. Генерация не требуется.");
            return;
        }
        logger.info("Файл отсутствует или содержит ошибки. Генерируем новый...");
        generate();
    }

    public void generate() throws IOException {
        Files.createDirectories(filePath.getParent());

        StringBuilder sb = new StringBuilder();
        for (Student s : getSampleStudents()) {
            sb.append(s.getName()).append(System.lineSeparator());
            for (Book b : s.getBooks()) {
                // Самый безопасный и "любимый" IntelliJ способ
                sb.append("%s;%s;%d;%d%s".formatted(
                        b.getTitle(),
                        b.getAuthor(),
                        b.getPages(),
                        b.getYear(),
                        System.lineSeparator()
                ));
            }
            sb.append(System.lineSeparator());
        }

        Files.writeString(filePath, sb.toString());
        logger.info("Тестовый файл успешно создан: %s".formatted(filePath.toAbsolutePath()));
    }

    public boolean isFileValid() {
        if (filePath == null) {
            logger.warning("Путь к файлу не установлен!");
            return false;
        }

        if (!Files.exists(filePath)) {
            logger.info(String.format("Файл не найден: %s", filePath.toAbsolutePath()));
            return false;
        }

        if (!Files.isReadable(filePath)) {
            logger.info(String.format("Файл существует, но не читается: %s", filePath.toAbsolutePath()));
            return false;
        }

        try {
            List<Student> students = parseFileSilently();
            logger.info(String.format("Файл успешно прочитан. Найдено студентов: %d", students.size()));
            return true;
        } catch (Exception e) {
            logger.log(Level.WARNING, "Файл содержит ошибки: %s".formatted(e.getMessage()), e);
            return false;
        }
    }

    private List<Student> parseFileSilently() throws IOException {
        List<List<String>> blocks = new ArrayList<>();
        blocks.add(new ArrayList<>());

        for (String line : Files.readAllLines(filePath)) {
            if (line.trim().isEmpty()) {
                if (!blocks.getLast().isEmpty()) {
                    blocks.add(new ArrayList<>());
                }
            } else {
                blocks.getLast().add(line);
            }
        }

        // Убираем последний пустой блок
        if (!blocks.isEmpty() && blocks.getLast().isEmpty()) {
            blocks.removeLast();
        }

        if (blocks.isEmpty()) {
            throw new IllegalStateException("Файл пустой или содержит только пустые строки");
        }

        List<Student> students = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            List<String> block = blocks.get(i);
            if (block.isEmpty()) continue;

            if (block.getFirst().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Студент %d: имя пустое".formatted(i + 1)
                );
            }

            students.add(getStudent(block));
        }

        return students;
    }

    private Student getStudent(List<String> block) {
        String name = block.getFirst().trim();
        List<Book> books = new ArrayList<>();

        for (int j = 1; j < block.size(); j++) {
            String bookLine = block.get(j).trim();
            if (bookLine.isEmpty()) continue;

            String[] parts = bookLine.split(";", -1);
            if (parts.length != 4) {
                throw new IllegalArgumentException(
                        "Студент '%s', книга %d: ожидается 4 части, разделённые ';'. Найдено: %d (строка: \"%s\")"
                                .formatted(name, j, parts.length, bookLine)
                );
            }

            try {
                Book book = new Book();
                book.setTitle(parts[0].trim());
                book.setAuthor(parts[1].trim());
                book.setPages(Integer.parseInt(parts[2].trim()));
                book.setYear(Integer.parseInt(parts[3].trim()));
                books.add(book);
            } catch (NumberFormatException _) {
                throw new IllegalArgumentException(
                        "Студент '%s', книга %d: страницы или год — не число (строка: \"%s\")"
                                .formatted(name, j, bookLine)
                );
            }
        }

        if (books.size() < 5) {
            throw new IllegalArgumentException(
                    "Студент '%s' имеет менее 5 книг (найдено: %d)".formatted(name, books.size())
            );
        }

        Student student = new Student();
        student.setName(name);
        student.setBooks(books);
        return student;
    }

    private List<Student> getSampleStudents() {
        return List.of(
                createStudent("Иван Иванов", List.of(
                        new Book("Война и мир", "Лев Толстой", 1225, 1869),
                        new Book("Clean Code", "Роберт Мартин", 464, 2008),
                        new Book("Effective Java", "Джошуа Блох", 416, 2017),
                        new Book("Java. Полное руководство", "Герберт Шилдт", 1488, 2018),
                        new Book("Sapiens", "Юваль Ной Харари", 512, 2011),
                        new Book("Head First Java", "Кэти Сьерра", 720, 2022),
                        new Book("1984", "Джордж Оруэлл", 328, 1949)
                )),
                createStudent("Мария Петрова", List.of(
                        new Book("Гарри Поттер и Тайная комната", "Дж. К. Роулинг", 359, 1998),
                        new Book("The Pragmatic Programmer", "Эндрю Хант", 352, 2019),
                        new Book("Чистая архитектура", "Роберт Мартин", 432, 2017),
                        new Book("Refactoring", "Мартин Фаулер", 448, 2018),
                        new Book("Domain-Driven Design", "Эрик Эванс", 560, 2003),
                        new Book("You Don't Know JS", "Кайл Симпсон", 98, 2014),
                        new Book("Алхимик", "Пауло Коэльо", 208, 1988)
                ))
        );
    }

    private Student createStudent(String name, List<Book> books) {
        Student s = new Student();
        s.setName(name);
        s.setBooks(books);
        return s;
    }
}