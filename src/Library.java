import java.util.*;
import java.io.*;

public class Library {
    private Map<String, Book> books = new HashMap<>();
    private Map<String, Member> members = new HashMap<>();

    private static final String BOOKS_FILE   = "books.txt";
    private static final String MEMBERS_FILE = "members.txt";

    // ── Book management ──────────────────────────────────────────────
    public boolean addBook(String isbn, String title, String author, int year) {
        if (books.containsKey(isbn)) return false;
        books.put(isbn, new Book(isbn, title, author, year));
        return true;
    }

    public boolean removeBook(String isbn) {
        Book book = books.get(isbn);
        if (book == null || !book.isAvailable()) return false;
        books.remove(isbn);
        return true;
    }

    public Book findBook(String isbn) { return books.get(isbn); }

    public List<Book> searchByTitle(String keyword) {
        List<Book> results = new ArrayList<>();
        for (Book b : books.values())
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())) results.add(b);
        return results;
    }

    public List<Book> searchByAuthor(String keyword) {
        List<Book> results = new ArrayList<>();
        for (Book b : books.values())
            if (b.getAuthor().toLowerCase().contains(keyword.toLowerCase())) results.add(b);
        return results;
    }

    public Collection<Book> getAllBooks() { return books.values(); }

    // ── Member management ────────────────────────────────────────────
    public boolean registerMember(String id, String name, String email) {
        if (members.containsKey(id)) return false;
        members.put(id, new Member(id, name, email));
        return true;
    }

    public Member findMember(String id) { return members.get(id); }
    public Collection<Member> getAllMembers() { return members.values(); }

    // ── Borrow / Return ──────────────────────────────────────────────
    public String borrowBook(String memberId, String isbn) {
        Member member = members.get(memberId);
        if (member == null) return "Member not found.";
        Book book = books.get(isbn);
        if (book == null) return "Book not found.";
        if (!book.isAvailable()) return "Book is currently borrowed by someone else.";
        if (member.getBorrowedIsbns().size() >= 3) return "Member has reached the 3-book borrowing limit.";
        book.setAvailable(false);
        member.borrowBook(isbn);
        return "Success";
    }

    public String returnBook(String memberId, String isbn) {
        Member member = members.get(memberId);
        if (member == null) return "Member not found.";
        if (!member.getBorrowedIsbns().contains(isbn)) return "This member did not borrow that book.";
        Book book = books.get(isbn);
        if (book == null) return "Book record not found.";
        book.setAvailable(true);
        member.returnBook(isbn);
        return "Success";
    }

    // ── Save to files ────────────────────────────────────────────────
    public void saveData() {
        // Save books
        try (PrintWriter pw = new PrintWriter(new FileWriter(BOOKS_FILE))) {
            for (Book b : books.values()) {
                pw.println(b.getIsbn() + "|" + b.getTitle() + "|" + b.getAuthor()
                        + "|" + b.getYear() + "|" + b.isAvailable());
            }
        } catch (IOException e) {
            System.out.println("  ✗ Could not save books: " + e.getMessage());
        }

        // Save members
        try (PrintWriter pw = new PrintWriter(new FileWriter(MEMBERS_FILE))) {
            for (Member m : members.values()) {
                // borrowed ISBNs joined by comma, or "none" if empty
                String borrowed = m.getBorrowedIsbns().isEmpty()
                        ? "none"
                        : String.join(",", m.getBorrowedIsbns());
                pw.println(m.getMemberId() + "|" + m.getName() + "|"
                        + m.getEmail() + "|" + borrowed);
            }
        } catch (IOException e) {
            System.out.println("  ✗ Could not save members: " + e.getMessage());
        }
    }

    // ── Load from files ──────────────────────────────────────────────
    public void loadData() {
        // Load books
        File booksFile = new File(BOOKS_FILE);
        if (booksFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(booksFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    // parts[0]=isbn, [1]=title, [2]=author, [3]=year, [4]=available
                    Book b = new Book(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]));
                    b.setAvailable(Boolean.parseBoolean(parts[4]));
                    books.put(b.getIsbn(), b);
                }
            } catch (IOException e) {
                System.out.println("  ✗ Could not load books: " + e.getMessage());
            }
        }

        // Load members
        File membersFile = new File(MEMBERS_FILE);
        if (membersFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(membersFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    // parts[0]=id, [1]=name, [2]=email, [3]=borrowed ISBNs
                    Member m = new Member(parts[0], parts[1], parts[2]);
                    if (!parts[3].equals("none")) {
                        for (String isbn : parts[3].split(",")) {
                            m.borrowBook(isbn);
                        }
                    }
                    members.put(m.getMemberId(), m);
                }
            } catch (IOException e) {
                System.out.println("  ✗ Could not load members: " + e.getMessage());
            }
        }
    }
}