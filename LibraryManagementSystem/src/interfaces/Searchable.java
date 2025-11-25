package interfaces;

import java.util.List;

public interface Searchable<T> {
    List<T> searchByTitle(String title);
    List<T> searchByAuthor(String author);
    List<T> searchByGenre(String genre);
    T searchById(int id);
    List<T> searchByKeyword(String keyword);
}