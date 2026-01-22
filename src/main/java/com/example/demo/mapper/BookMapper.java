package com.example.demo.mapper;

import com.example.demo.db.Book;
import com.example.demo.google.GoogleBook;
import com.example.demo.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toBook(GoogleBook googleBook, String googleId) {

        if (googleBook == null ||
                googleBook.items() == null ||
                googleBook.items().isEmpty()) {
            throw new BadRequestException("No data returned from Google Books");
        }

        GoogleBook.Item item = googleBook.items().get(0);
        GoogleBook.VolumeInfo info = item.volumeInfo();

        if (info == null || info.title() == null) {
            throw new BadRequestException("Incomplete Google book data");
        }

        String author = (info.authors() == null || info.authors().isEmpty())
                ? "UNKNOWN"
                : clean(info.authors().get(0));

        return new Book(
                googleId,
                clean(info.title()),
                author,
                info.pageCount()
        );
    }

    private String clean(String value) {
        return value == null
                ? null
                : value.replaceAll("[^\\p{Print}]", "").trim();
    }
}

