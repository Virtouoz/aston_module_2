package com.learn.util;

import com.learn.exception.DataGenerationException;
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
    private final Path filePath;

    public DataGenerator(Path filePath) {
        this.filePath = filePath;
    }

    public void generateIfNeeded() {
        if (isFileValid()) {
            logger.info("Файл students.txt уже существует и полностью валиден. Генерация не требуется.");
            return;
        }
        logger.info("Файл отсутствует или содержит ошибки. Генерируем новый...");
        generate();
    }

    public void generate() {
        if(filePath == null || filePath.toString().isEmpty()) {
            throw new DataGenerationException("File path is empty.");
        }
        try {
            Files.createDirectories(filePath.getParent());
            StringBuilder sb = new StringBuilder();
            for (Student s : getSampleStudents()) {
                sb.append(s.getName()).append(System.lineSeparator());
                for (Book b : s.getBooks()) {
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
        } catch (IOException e) {
            throw new DataGenerationException("Не удалось создать файл: " + filePath, e);
        }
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
            parseFileSilently();
            logger.info("Файл успешно прочитан.");
            return true;
        } catch (Exception e) {
            logger.log(Level.WARNING, "Файл содержит ошибки: %s".formatted(e.getMessage()), e);

            return false;
        }
    }

    private void parseFileSilently() throws IOException {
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

        if (blocks.isEmpty()) {
            throw new DataGenerationException("Файл пустой или содержит только пустые строки");
        } else if (blocks.getLast().isEmpty()) {
            blocks.removeLast();
        }

        blocks.forEach(el -> {
                    if (!el.isEmpty() && el.getFirst().trim().isEmpty()) {
                        throw new DataGenerationException("Студент: имя пустое");
                    }
                }
        );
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