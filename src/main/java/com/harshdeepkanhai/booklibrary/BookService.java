package com.harshdeepkanhai.booklibrary;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BookService {
    private final Map<Long, Book> books = new HashMap<>();
    private long nextId = 1;

    public BookService() {
        addBook("Idgaah", "Premchand");
        addBook("Harry Potter and the Sorceror's Stone", "J.K. Rowling");
        addBook("The Time Machine", "H.G. Wells");
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public Optional<Book> getBookById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    public Book addBook(String title, String author) {
        Book book = new Book(nextId++, title, author);
        books.put(book.getId(), book);
        return book;
    }

    public Optional<Book> deleteBookById(Long id) {
        return Optional.ofNullable(books.remove(id));
    }

}
