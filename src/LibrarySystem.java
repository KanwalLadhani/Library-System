import java.util.*;

public class LibrarySystem {

    static Library library = new Library();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        library.loadData();
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║    📚 Library  Manager       ║");
        System.out.println("╚══════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> bookMenu();
                case "2" -> memberMenu();
                case "3" -> borrowReturnMenu();
                case "4" -> running = false;
                default  -> System.out.println("  ✗ Invalid option.");
            }
        }
        library.saveData();
        System.out.println("\n  Goodbye! 👋\n");
    }

    // ── Menus ────────────────────────────────────────────────────────
    static void printMainMenu() {
        System.out.println("\n┌─────────────────────────────┐");
        System.out.println("│         MAIN MENU           │");
        System.out.println("├─────────────────────────────┤");
        System.out.println("│  1. Book Management         │");
        System.out.println("│  2. Member Management       │");
        System.out.println("│  3. Borrow / Return         │");
        System.out.println("│  4. Exit                    │");
        System.out.println("└─────────────────────────────┘");
        System.out.print("  Choose: ");
    }

    static void bookMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n── Book Management ──────────");
            System.out.println("  1. Add book");
            System.out.println("  2. Remove book");
            System.out.println("  3. Search by title");
            System.out.println("  4. Search by author");
            System.out.println("  5. List all books");
            System.out.println("  6. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> addBook();
                case "2" -> removeBook();
                case "3" -> searchTitle();
                case "4" -> searchAuthor();
                case "5" -> listBooks();
                case "6" -> back = true;
                default  -> System.out.println("  ✗ Invalid option.");
            }
        }
    }

    static void memberMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n── Member Management ────────");
            System.out.println("  1. Register member");
            System.out.println("  2. View member details");
            System.out.println("  3. List all members");
            System.out.println("  4. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> registerMember();
                case "2" -> viewMember();
                case "3" -> listMembers();
                case "4" -> back = true;
                default  -> System.out.println("  ✗ Invalid option.");
            }
        }
    }

    static void borrowReturnMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n── Borrow / Return ──────────");
            System.out.println("  1. Borrow a book");
            System.out.println("  2. Return a book");
            System.out.println("  3. Back");
            System.out.print("  Choose: ");
            switch (sc.nextLine().trim()) {
                case "1" -> borrowBook();
                case "2" -> returnBook();
                case "3" -> back = true;
                default  -> System.out.println("  ✗ Invalid option.");
            }
        }
    }

    // ── Book actions ─────────────────────────────────────────────────
    static void addBook() {
        System.out.print("  ISBN   : "); String isbn = sc.nextLine().trim();
        System.out.print("  Title  : "); String title = sc.nextLine().trim();
        System.out.print("  Author : "); String author = sc.nextLine().trim();
        System.out.print("  Year   : ");
        int year;
        try { year = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  ✗ Invalid year."); return; }

        if (library.addBook(isbn, title, author, year))
            System.out.println("  ✓ Book added successfully.");
        else
            System.out.println("  ✗ A book with that ISBN already exists.");
    }

    static void removeBook() {
        System.out.print("  ISBN to remove: "); String isbn = sc.nextLine().trim();
        if (library.removeBook(isbn))
            System.out.println("  ✓ Book removed.");
        else
            System.out.println("  ✗ Book not found or currently borrowed.");
    }

    static void searchTitle() {
        System.out.print("  Title keyword: ");
        List<Book> results = library.searchByTitle(sc.nextLine().trim());
        printBookList(results);
    }

    static void searchAuthor() {
        System.out.print("  Author keyword: ");
        List<Book> results = library.searchByAuthor(sc.nextLine().trim());
        printBookList(results);
    }

    static void listBooks() {
        var books = library.getAllBooks();
        if (books.isEmpty()) { System.out.println("  No books in the library."); return; }
        System.out.println("\n  ── All Books (" + books.size() + ") ──────────────");
        int i = 1;
        for (Book b : books) {
            System.out.println("\n  [" + i++ + "]");
            System.out.println(b);
        }
    }

    static void printBookList(List<Book> books) {
        if (books.isEmpty()) { System.out.println("  No books found."); return; }
        System.out.println("\n  Found " + books.size() + " result(s):");
        int i = 1;
        for (Book b : books) {
            System.out.println("\n  [" + i++ + "]");
            System.out.println(b);
        }
    }

    // ── Member actions ───────────────────────────────────────────────
    static void registerMember() {
        System.out.print("  Member ID : "); String id = sc.nextLine().trim();
        System.out.print("  Name      : "); String name = sc.nextLine().trim();
        System.out.print("  Email     : "); String email = sc.nextLine().trim();

        if (library.registerMember(id, name, email))
            System.out.println("  ✓ Member registered.");
        else
            System.out.println("  ✗ Member ID already exists.");
    }

    static void viewMember() {
        System.out.print("  Member ID: ");
        Member m = library.findMember(sc.nextLine().trim());
        if (m == null) { System.out.println("  ✗ Member not found."); return; }
        System.out.println("\n" + m);
        if (!m.getBorrowedIsbns().isEmpty()) {
            System.out.println("  Borrowed books:");
            for (String isbn : m.getBorrowedIsbns()) {
                Book b = library.findBook(isbn);
                System.out.println("    - " + (b != null ? b.getTitle() + " (" + isbn + ")" : isbn));
            }
        }
    }

    static void listMembers() {
        var members = library.getAllMembers();
        if (members.isEmpty()) { System.out.println("  No members registered."); return; }
        System.out.println("\n  ── All Members (" + members.size() + ") ─────────────");
        int i = 1;
        for (Member m : members) {
            System.out.println("\n  [" + i++ + "]");
            System.out.println(m);
        }
    }

    // ── Borrow / Return actions ──────────────────────────────────────
    static void borrowBook() {
        System.out.print("  Member ID : "); String memberId = sc.nextLine().trim();
        System.out.print("  Book ISBN : "); String isbn = sc.nextLine().trim();
        String result = library.borrowBook(memberId, isbn);
        if (result.equals("Success"))
            System.out.println("  ✓ Book borrowed successfully.");
        else
            System.out.println("  ✗ " + result);
    }

    static void returnBook() {
        System.out.print("  Member ID : "); String memberId = sc.nextLine().trim();
        System.out.print("  Book ISBN : "); String isbn = sc.nextLine().trim();
        String result = library.returnBook(memberId, isbn);
        if (result.equals("Success"))
            System.out.println("  ✓ Book returned successfully.");
        else
            System.out.println("  ✗ " + result);
    }

}