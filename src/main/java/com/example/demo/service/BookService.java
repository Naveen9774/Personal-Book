package com.example.demo.service;


import com.example.demo.db.Book;
import com.example.demo.db.BookRepository;
import com.example.demo.google.GoogleBook;
import com.example.demo.google.GoogleBookService;
import com.example.demo.mapper.BookMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository repository;
    private final GoogleBookService googleBookService;
    private final BookMapper mapper;

    public BookService(BookRepository repository,
                       GoogleBookService googleBookService,
                       BookMapper mapper) {
        this.repository = repository;
        this.googleBookService = googleBookService;
        this.mapper = mapper;
    }

    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    @Transactional
    public Book addBookByGoogleId(String googleId) {
        GoogleBook googleBook = googleBookService.getVolumeById(googleId);
        Book book = mapper.toBook(googleBook, googleId);
        return repository.save(book);
    }
}

