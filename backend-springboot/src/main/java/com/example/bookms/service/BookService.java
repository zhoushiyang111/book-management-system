package com.example.bookms.service;

import com.example.bookms.model.Book;
import com.example.bookms.model.PageResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class BookService {
    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public BookService() {
        create(new Book(null, "三体", "刘慈欣", 2008, "9787536692930"));
        create(new Book(null, "活着", "余华", 1993, "9787506365437"));
        create(new Book(null, "深入理解Java虚拟机", "周志明", 2019, "9787111641247"));
        create(new Book(null, "百年孤独", "马尔克斯", 1967, "9787544291170"));
        create(new Book(null, "追风筝的人", "卡勒德·胡赛尼", 2003, "9787208061644"));
        create(new Book(null, "红楼梦", "曹雪芹", 1791, "9787020002207"));
        create(new Book(null, "三国演义", "罗贯中", 1522, "9787020008728"));
        create(new Book(null, "水浒传", "施耐庵", 1589, "9787020008735"));
        create(new Book(null, "西游记", "吴承恩", 1592, "9787020008742"));
        create(new Book(null, "围城", "钱钟书", 1947, "9787020024759"));
    }

    public List<Book> findAll() {
        List<Book> result = new ArrayList<>(store.values());
        result.sort(Comparator.comparing(Book::getId));
        return result;
    }

    public List<Book> search(String keyword) {
        return findAll().stream()
                .filter(book -> {
                    if (keyword == null || keyword.trim().isEmpty()) {
                        return true;
                    }
                    String lowerKeyword = keyword.toLowerCase();
                    return book.getTitle().toLowerCase().contains(lowerKeyword)
                            || book.getAuthor().toLowerCase().contains(lowerKeyword);
                })
                .collect(Collectors.toList());
    }

    public PageResponse<Book> findAllWithPagination(int page, int size) {
        return paginate(findAll(), page, size);
    }

    public PageResponse<Book> searchWithPagination(String keyword, int page, int size) {
        List<Book> filtered = search(keyword);
        return paginate(filtered, page, size);
    }

    private PageResponse<Book> paginate(List<Book> allBooks, int page, int size) {
        int totalElements = allBooks.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, totalElements);
        
        List<Book> content;
        if (fromIndex >= totalElements) {
            content = new ArrayList<>();
        } else {
            content = allBooks.subList(fromIndex, toIndex);
        }
        
        return new PageResponse<>(content, totalElements, totalPages, page, size);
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
