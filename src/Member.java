import java.util.ArrayList;
import java.util.List;

public class Member {
    private String memberId;
    private String name;
    private String email;
    private List<String> borrowedIsbns;

    public Member(String memberId, String name, String email) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.borrowedIsbns = new ArrayList<>();
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<String> getBorrowedIsbns() { return borrowedIsbns; }

    public void borrowBook(String isbn) { borrowedIsbns.add(isbn); }
    public void returnBook(String isbn) { borrowedIsbns.remove(isbn); }

    @Override
    public String toString() {
        return String.format("  ID      : %s\n  Name    : %s\n  Email   : %s\n  Borrowed: %d book(s)",
                memberId, name, email, borrowedIsbns.size());
    }
}