package collections;

import model.Book;
import model.Member;
import model.Loan;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class LibraryCache<K, V> {
    private final Map<K, V> cache;
    private final int maxSize;
    private final Queue<K> accessOrder;

    public LibraryCache(int maxSize) {
        this.maxSize = maxSize;
        this.cache = new ConcurrentHashMap<>();
        this.accessOrder = new LinkedList<>();
    }

    public void put(K key, V value) {
        if (cache.size() >= maxSize) {
            K oldestKey = accessOrder.poll();
            if (oldestKey != null) {
                cache.remove(oldestKey);
            }
        }
        cache.put(key, value);
        accessOrder.offer(key);
    }

    public V get(K key) {
        V value = cache.get(key);
        if (value != null) {
            // Move to end of queue (most recently used)
            accessOrder.remove(key);
            accessOrder.offer(key);
        }
        return value;
    }

    public void remove(K key) {
        cache.remove(key);
        accessOrder.remove(key);
    }

    public boolean containsKey(K key) {
        return cache.containsKey(key);
    }

    public int size() {
        return cache.size();
    }

    public void clear() {
        cache.clear();
        accessOrder.clear();
    }

    public Collection<V> getAllValues() {
        return cache.values();
    }

    public Set<K> getAllKeys() {
        return cache.keySet();
    }
}

// Specialized cache classes
class BookCache extends LibraryCache<Integer, Book> {
    public BookCache(int maxSize) {
        super(maxSize);
    }

    public List<Book> searchBooksByTitle(String title) {
        List<Book> results = new ArrayList<>();
        for (Book book : getAllValues()) {
            if (book.getTitle().toLowerCase().contains(title.toLowerCase())) {
                results.add(book);
            }
        }
        return results;
    }

    public List<Book> getBooksByGenre(String genre) {
        List<Book> results = new ArrayList<>();
        for (Book book : getAllValues()) {
            if (book.getGenre().equalsIgnoreCase(genre)) {
                results.add(book);
            }
        }
        return results;
    }
}

class MemberCache extends LibraryCache<Integer, Member> {
    public MemberCache(int maxSize) {
        super(maxSize);
    }

    public List<Member> searchMembersByName(String name) {
        List<Member> results = new ArrayList<>();
        for (Member member : getAllValues()) {
            if (member.getName().toLowerCase().contains(name.toLowerCase())) {
                results.add(member);
            }
        }
        return results;
    }
}