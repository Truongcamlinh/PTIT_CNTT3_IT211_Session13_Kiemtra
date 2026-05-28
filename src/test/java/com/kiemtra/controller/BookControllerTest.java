package com.kiemtra.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.kiemtra.entity.Book;
import com.kiemtra.exception.BookNotFoundException;
import com.kiemtra.exception.GlobalExceptionHandler;
import com.kiemtra.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(BookController.class)
@Import(GlobalExceptionHandler.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookService bookService;

    @Test
    void getAllBooks_returnOkAndJsonList() throws Exception {
        List<Book> books = List.of(
                new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5),
                new Book(2L, "Effective Java", "Joshua Bloch", "Programming", 3));
        when(bookService.getAllBooks()).thenReturn(books);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Effective Java"));
    }

    @Test
    void getBookById_found_returnOkAndJsonObject() throws Exception {
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5);
        when(bookService.getBookById(1L)).thenReturn(book);

        mockMvc.perform(get("/api/books/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.author").value("Robert C. Martin"))
                .andExpect(jsonPath("$.category").value("Programming"))
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    void getBookById_notFound_returnNotFound() throws Exception {
        when(bookService.getBookById(99L)).thenThrow(new BookNotFoundException(99L));

        mockMvc.perform(get("/api/books/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found with id: 99"));
    }

    @Test
    void createBook_returnCreatedAndJsonObject() throws Exception {
        Book request = new Book(null, "Domain-Driven Design", "Eric Evans", "Software Design", 4);
        Book createdBook = new Book(1L, "Domain-Driven Design", "Eric Evans", "Software Design", 4);
        when(bookService.createBook(request)).thenReturn(createdBook);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/books/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Domain-Driven Design"))
                .andExpect(jsonPath("$.author").value("Eric Evans"))
                .andExpect(jsonPath("$.category").value("Software Design"))
                .andExpect(jsonPath("$.quantity").value(4));
    }

    @Test
    void createBook_invalidRequest_returnBadRequest() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Title is required"))
                .andExpect(jsonPath("$.author").value("Author is required"))
                .andExpect(jsonPath("$.category").value("Category is required"))
                .andExpect(jsonPath("$.quantity").value("Quantity is required"));
    }

    @Test
    void updateBook_returnOkAndJsonObject() throws Exception {
        Book request = new Book(null, "Clean Code Updated", "Robert C. Martin", "Programming", 10);
        Book updatedBook = new Book(1L, "Clean Code Updated", "Robert C. Martin", "Programming", 10);
        when(bookService.updateBook(1L, request)).thenReturn(updatedBook);

        mockMvc.perform(put("/api/books/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Clean Code Updated"))
                .andExpect(jsonPath("$.quantity").value(10));
    }

    @Test
    void updateBook_notFound_returnNotFound() throws Exception {
        Book request = new Book(null, "Missing Book", "Unknown", "Unknown", 1);
        when(bookService.updateBook(99L, request)).thenThrow(new BookNotFoundException(99L));

        mockMvc.perform(put("/api/books/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found with id: 99"));
    }

    @Test
    void patchBook_returnOkAndJsonObject() throws Exception {
        Book request = new Book(null, null, null, null, 20);
        Book patchedBook = new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 20);
        when(bookService.patchBook(1L, request)).thenReturn(patchedBook);

        mockMvc.perform(patch("/api/books/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.quantity").value(20));
    }

    @Test
    void patchBook_notFound_returnNotFound() throws Exception {
        Book request = new Book(null, null, null, null, 20);
        when(bookService.patchBook(99L, request)).thenThrow(new BookNotFoundException(99L));

        mockMvc.perform(patch("/api/books/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found with id: 99"));
    }

    @Test
    void deleteBook_returnNoContent() throws Exception {
        mockMvc.perform(delete("/api/books/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteBook_notFound_returnNotFound() throws Exception {
        org.mockito.Mockito.doThrow(new BookNotFoundException(99L))
                .when(bookService).deleteBook(99L);

        mockMvc.perform(delete("/api/books/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book not found with id: 99"));
    }
}
