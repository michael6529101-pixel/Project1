package service;
import java.util.ArrayList;
import java.util.List;
import model.Book;
public class LibraryService {
    private final ArrayList<Book> books = new ArrayList<>();
    public boolean addBook(Book b) {
        if (searchBook(b.getBookId()) != null) return false;
        books.add(b); return true;
    }
    public List<Book> getAllBooks() { return new ArrayList<>(books); }
    public Book searchBook(String id) {
        for (Book b : books) if (b.getBookId().equalsIgnoreCase(id.trim())) return b;
        return null;
    }
    public boolean updateBook(String id, String title, String author, String category, int total) {
        Book b = searchBook(id);
        if (b == null || total < b.getIssuedCopies()) return false;
        int issued = b.getIssuedCopies();
        b.setTitle(title); b.setAuthor(author); b.setCategory(category);
        b.setTotalCopies(total); b.setAvailableCopies(total - issued);
        return true;
    }
    public boolean deleteBook(String id) {
        Book b = searchBook(id);
        if (b == null || b.getIssuedCopies() > 0) return false;
        return books.remove(b);
    }
    public boolean issueBook(String id) {
        Book b = searchBook(id);
        if (b == null || b.getAvailableCopies() <= 0) return false;
        b.setAvailableCopies(b.getAvailableCopies() - 1); return true;
    }
    public boolean returnBook(String id) {
        Book b = searchBook(id);
        if (b == null || b.getAvailableCopies() >= b.getTotalCopies()) return false;
        b.setAvailableCopies(b.getAvailableCopies() + 1); return true;
    }
}
