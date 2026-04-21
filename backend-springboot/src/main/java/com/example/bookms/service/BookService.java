package com.example.bookms.service;

import com.example.bookms.model.Book;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookService {
    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public BookService() {
        create(new Book(null, "三体", "刘慈欣", 2008, "9787536692930"));
        create(new Book(null, "活着", "余华", 1993, "9787506365437"));
        create(new Book(null, "深入理解Java虚拟机", "周志明", 2019, "9787111641247"));
    }

    public List<Book> findAll() {
        List<Book> result = new ArrayList<>(store.values());
        result.sort(Comparator.comparing(Book::getId));
        return result;
    }

    public Book findById(Long id) {
        return store.get(id);
    }

    public Book create(Book book) {
        Long id = idGenerator.incrementAndGet();
        Book created = new Book(id, book.getTitle(), book.getAuthor(), book.getPublishYear(), book.getIsbn());
        store.put(id, created);
        return created;
    }

    public Book update(Long id, Book payload) {
        if (!store.containsKey(id)) {
            return null;
        }
        Book updated = new Book(id, payload.getTitle(), payload.getAuthor(), payload.getPublishYear(), payload.getIsbn());
        store.put(id, updated);
        return updated;
    }

    public boolean delete(Long id) {
        return store.remove(id) != null;
    }
}
