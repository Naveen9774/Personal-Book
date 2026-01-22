package com.example.demo;

import com.example.demo.exception.BadRequestException;
import com.example.demo.google.GoogleBook;
import com.example.demo.mapper.BookMapper;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertThrows;

public class BookMapperTest {

    private final BookMapper mapper = new BookMapper();

    @Test
    public void shouldRejectIncompleteData() {
        GoogleBook gb = new GoogleBook(null, 0, List.of());
        assertThrows(BadRequestException.class,
                () -> mapper.toBook(gb, "1"));
    }
}
