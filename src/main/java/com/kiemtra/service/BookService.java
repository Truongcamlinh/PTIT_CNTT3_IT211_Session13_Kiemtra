package com.kiemtra.service;

import com.kiemtra.entity.Book;
import com.kiemtra.exception.BookNotFoundException;
import com.kiemtra.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {

    private final BookRepository bookRepository;

    public List<Book> getAllBooks() {
        log.debug("Getting all books");
        List<Book> books = bookRepository.findAll();
        log.info("Retrieved {} books", books.size());
        return books;
    }

    public Book getBookById(Long id) {
        log.debug("Getting book by id: {}", id);
        Book book = findBookOrThrow(id);
        log.info("Retrieved book id {}", id);
        return book;
    }

    public Book createBook(Book book) {
        log.debug("Creating book: {}", book);
        book.setId(null);
        Book savedBook = bookRepository.save(book);
        log.info("Created book id {}", savedBook.getId());
        return savedBook;
    }

    @Transactional
    public Book updateBook(Long id, Book book) {
        log.debug("Updating book id {} with data: {}", id, book);
        Book existingBook = findBookOrThrow(id);
        existingBook.setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setCategory(book.getCategory());
        existingBook.setQuantity(book.getQuantity());
        Book updatedBook = bookRepository.save(existingBook);
        log.info("Updated book id {}", id);
        return updatedBook;
    }

    @Transactional
    public Book patchBook(Long id, Book book) {
        log.debug("Patching book id {} with data: {}", id, book);
        Book existingBook = findBookOrThrow(id);

        if (book.getTitle() != null) {
            existingBook.setTitle(book.getTitle());
        }
        if (book.getAuthor() != null) {
            existingBook.setAuthor(book.getAuthor());
        }
        if (book.getCategory() != null) {
            existingBook.setCategory(book.getCategory());
        }
        if (book.getQuantity() != null) {
            existingBook.setQuantity(book.getQuantity());
        }

        Book updatedBook = bookRepository.save(existingBook);
        log.info("Patched book id {}", id);
        return updatedBook;
    }

    public void deleteBook(Long id) {
        log.debug("Deleting book id: {}", id);
        Book book = findBookOrThrow(id);
        bookRepository.delete(book);
        log.info("Deleted book id {}", id);
    }

    private Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Book not found with id: {}", id);
                    return new BookNotFoundException(id);
                });
    }
}
