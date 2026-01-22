package com.example.demo;


import com.example.demo.db.Book;
import com.example.demo.service.BookService;
import com.example.demo.google.GoogleBook;
import com.example.demo.google.GoogleBookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BookController {

    private final BookService bookService;
    private final GoogleBookService googleBookService;

    public BookController(BookService bookService,
                          GoogleBookService googleBookService) {
        this.bookService = bookService;
        this.googleBookService = googleBookService;
    }

    @GetMapping("/books")
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @PostMapping("/books/{googleId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@PathVariable String googleId) {
        return bookService.addBookByGoogleId(googleId);
    }

    // EXISTING endpoint untouched
    @GetMapping("/google")
    public GoogleBook searchGoogleBooks(
            @RequestParam("q") String query,
            @RequestParam(value = "maxResults", required = false) Integer maxResults,
            @RequestParam(value = "startIndex", required = false) Integer startIndex) {
        return googleBookService.searchBooks(query, maxResults, startIndex);
    }
}

