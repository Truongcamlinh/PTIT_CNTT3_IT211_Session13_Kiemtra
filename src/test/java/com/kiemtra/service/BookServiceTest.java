package com.kiemtra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import com.kiemtra.entity.Book;
import com.kiemtra.exception.BookNotFoundException;
import com.kiemtra.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void getAllBooks_returnList() {
        List<Book> books = List.of(
                new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5),
                new Book(2L, "Effective Java", "Joshua Bloch", "Programming", 3));
        when(bookRepository.findAll()).thenReturn(books);

        List<Book> result = bookService.getAllBooks();

        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(books);
    }

    @Test
    void getBookById_found() {
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Book result = bookService.getBookById(1L);

        assertThat(result).isEqualTo(book);
    }

    @Test
    void getBookById_notFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book not found with id: 99");
    }

    @Test
    void createBook_success() {
        Book input = new Book(null, "Domain-Driven Design", "Eric Evans", "Software Design", 4);
        Book savedBook = new Book(1L, "Domain-Driven Design", "Eric Evans", "Software Design", 4);
        when(bookRepository.save(input)).thenReturn(savedBook);

        Book result = bookService.createBook(input);

        assertThat(result).isEqualTo(savedBook);
        verify(bookRepository, times(1)).save(input);
    }

    @Test
    void updateBook_success() {
        Book existingBook = new Book(1L, "Old Title", "Old Author", "Old Category", 1);
        Book updateRequest = new Book(null, "New Title", "New Author", "New Category", 10);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(existingBook)).thenReturn(existingBook);

        Book result = bookService.updateBook(1L, updateRequest);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getAuthor()).isEqualTo("New Author");
        assertThat(result.getCategory()).isEqualTo("New Category");
        assertThat(result.getQuantity()).isEqualTo(10);
        verify(bookRepository).save(existingBook);
    }

    @Test
    void updateBook_notFound() {
        Book updateRequest = new Book(null, "New Title", "New Author", "New Category", 10);
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.updateBook(99L, updateRequest))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book not found with id: 99");
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void patchBook_allFields_success() {
        Book existingBook = new Book(1L, "Old Title", "Old Author", "Old Category", 1);
        Book patchRequest = new Book(null, "Patched Title", "Patched Author", "Patched Category", 8);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(existingBook)).thenReturn(existingBook);

        Book result = bookService.patchBook(1L, patchRequest);

        assertThat(result.getTitle()).isEqualTo("Patched Title");
        assertThat(result.getAuthor()).isEqualTo("Patched Author");
        assertThat(result.getCategory()).isEqualTo("Patched Category");
        assertThat(result.getQuantity()).isEqualTo(8);
        verify(bookRepository).save(existingBook);
    }

    @Test
    void patchBook_noFields_success() {
        Book existingBook = new Book(1L, "Old Title", "Old Author", "Old Category", 1);
        Book patchRequest = new Book(null, null, null, null, null);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(existingBook)).thenReturn(existingBook);

        Book result = bookService.patchBook(1L, patchRequest);

        assertThat(result.getTitle()).isEqualTo("Old Title");
        assertThat(result.getAuthor()).isEqualTo("Old Author");
        assertThat(result.getCategory()).isEqualTo("Old Category");
        assertThat(result.getQuantity()).isEqualTo(1);
        verify(bookRepository).save(existingBook);
    }

    @Test
    void patchBook_notFound() {
        Book patchRequest = new Book(null, null, null, null, 8);
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.patchBook(99L, patchRequest))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book not found with id: 99");
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void deleteBook_success() {
        Book book = new Book(1L, "Clean Code", "Robert C. Martin", "Programming", 5);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.deleteBook(1L);

        verify(bookRepository).delete(book);
    }

    @Test
    void deleteBook_notFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.deleteBook(99L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book not found with id: 99");
        verify(bookRepository, never()).delete(any(Book.class));
    }
}
