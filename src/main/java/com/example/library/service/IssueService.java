package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.entity.IssueRecord;
import com.example.library.entity.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.IssueRecordRepository;
import com.example.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class IssueService {

    private final IssueRecordRepository issueRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public IssueService(IssueRecordRepository issueRecordRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.issueRecordRepository = issueRecordRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void issueBook(Long bookId, String username) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException("No copies available");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        IssueRecord record = IssueRecord.builder()
                .book(book)
                .user(user)
                .issueDate(LocalDate.now())
                .isReturned(false)
                .build();

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);
        issueRecordRepository.save(record);
    }

    @Transactional
    public void returnBook(Long recordId) {
        IssueRecord record = issueRecordRepository.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (record.isReturned()) {
            return;
        }

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        record.setReturned(true);
        record.setReturnDate(LocalDate.now());
        issueRecordRepository.save(record);
    }

    public List<IssueRecord> findAll() {
        return issueRecordRepository.findAll();
    }

    public List<IssueRecord> findByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return issueRecordRepository.findByUser(user);
    }
}
