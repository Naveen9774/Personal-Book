package com.example.demo;

import com.example.demo.db.BookRepository;
import com.example.demo.google.GoogleBook;
import com.example.demo.google.GoogleBookService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @MockBean
    private GoogleBookService googleBookService;

    @BeforeEach
    void setup() {
        bookRepository.deleteAll();
    }

    @Test
    void addBook_validGoogleId_returns201_andPersistsBook() throws Exception {

        GoogleBook googleBook = buildValidGoogleBook();

        when(googleBookService.getBookById("test123"))
                .thenReturn(googleBook);

        mockMvc.perform(post("/books/test123"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("test123"))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                .andExpect(jsonPath("$.pageCount").value(412));

        assertThat(bookRepository.count()).isEqualTo(1);
    }

    @Test
    void addBook_invalidGoogleId_returns400_andDoesNotPersist() throws Exception {

        when(googleBookService.getBookById("badId"))
                .thenReturn(null);

        mockMvc.perform(post("/books/badId"))
                .andExpect(status().isBadRequest());

        assertThat(bookRepository.count()).isEqualTo(0);
    }

    private GoogleBook buildValidGoogleBook() {

        GoogleBook.VolumeInfo volumeInfo =
                new GoogleBook.VolumeInfo(
                        "Effective Java",
                        List.of("Joshua Bloch"),
                        "2018",
                        "Addison-Wesley",
                        412,
                        "BOOK",
                        "NOT_MATURE",
                        List.of("Programming"),
                        "en",
                        "previewLink",
                        "infoLink"
                );

        GoogleBook.Item item =
                new GoogleBook.Item(
                        "test123",
                        "selfLink",
                        volumeInfo,
                        null
                );

        return new GoogleBook(
                "books#volumes",
                1,
                List.of(item)
        );
    }
}