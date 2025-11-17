package com.learn.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Student {
    private String name;
    private List<Book> books = new ArrayList<>();

    public Student() {
    }

    public Student(String name, List<Book> books) {
        this.books = books != null ? new ArrayList<>(books) : new ArrayList<>();
        this.name = name;
    }

    public static Student fromStringLines(List<String> lines) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Пустой блок студента");
        }
        String name = lines.getFirst().trim();
        List<Book> books = lines.stream()
                .skip(1)
                .filter(s -> !s.isBlank())
                .map(Book::fromString)
                .toList();

        if (books.size() < 5) {
            throw new IllegalArgumentException("У студента " + name + " менее 5 книг");
        }
        return new Student(name, books);
    }

    public List<Book> getBooks() {
        return Collections.unmodifiableList(books);
    }

    public void setBooks(List<Book> books) {
        this.books = new ArrayList<>(books);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Student{" +
                "books=" + books +
                ", name='" + name + '\'' +
                '}';
    }
}
