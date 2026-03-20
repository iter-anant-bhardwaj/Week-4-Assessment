package com.capgemini.model.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.capgemini.model.entity.Book;
import com.capgemini.model.repository.BookRepository;

@Service
public class BookService {

	@Autowired
    private BookRepository repo;

    public Book addBook(Book book) {
        book.setBorrowedCopies(0);
        return repo.save(book);
    }

    public List<Book> getAllBooks() {
        return repo.findAll();
    }

    public Object getBook(Integer id) {
        Optional<Book> optional = repo.findById(id);

        if (optional.isEmpty()) {
            return message("Book not found");
        }

        return optional.get();
    }

    public Object updateBook(Integer id, Book updatedBook) {
        Optional<Book> optional = repo.findById(id);

        if (optional.isEmpty()) {
            return message("Book not found");
        }

        Book book = optional.get();
        book.setTitle(updatedBook.getTitle());
        book.setAuthor(updatedBook.getAuthor());
        book.setAvailableCopies(updatedBook.getAvailableCopies());

        return repo.save(book);
    }

    public Map<String, String> deleteBook(Integer id) {
        Optional<Book> optional = repo.findById(id);

        if (optional.isEmpty()) {
            return message("Book not found");
        }

        repo.delete(optional.get());
        return message("Book deleted successfully");
    }

    public Map<String, String> borrowBook(Integer id) {
        Optional<Book> optional = repo.findById(id);

        if (optional.isEmpty()) {
            return message("Book not found");
        }

        Book book = optional.get();

        if (book.getAvailableCopies() <= 0) {
            return message("No copies available");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.setBorrowedCopies(book.getBorrowedCopies() + 1);

        repo.save(book);
        return message("Book borrowed successfully");
    }

    public Map<String, String> returnBook(Integer id) {
        Optional<Book> optional = repo.findById(id);

        if (optional.isEmpty()) {
            return message("Book not found");
        }

        Book book = optional.get();

        if (book.getBorrowedCopies() <= 0) {
            return message("No borrowed books to return");
        }

        book.setBorrowedCopies(book.getBorrowedCopies() - 1);
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        repo.save(book);
        return message("Book returned successfully");
    }

    private Map<String, String> message(String msg) {
        Map<String, String> map = new HashMap<>();
        map.put("message", msg);
        return map;
    }
}