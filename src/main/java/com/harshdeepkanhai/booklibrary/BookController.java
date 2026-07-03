package com.harshdeepkanhai.booklibrary;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public Optional<Book> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @PostMapping
    public Book addBook(@RequestBody BookRequest bookRequest) {
        return bookService.addBook(bookRequest.title(), bookRequest.author());
    }

    @DeleteMapping("/{id}")
    public Optional<Book> deleteBookById(@PathVariable Long id) {
        return bookService.deleteBookById(id);
    }
}
