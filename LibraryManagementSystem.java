import java.io.*;
import java.util.*;

// Custom Exception for domain-specific error handling
class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }
}

// Abstract Base Class demonstrating Abstraction & Encapsulation
abstract class LibraryItem implements Serializable {
    private final String id;
    private final String title;
    private boolean isIssued;
    private String issuedTo;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
        this.isIssued = false;
        this.issuedTo = null;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public boolean isIssued() { return isIssued; }
    public String getIssuedTo() { return issuedTo; }

    public void issue(String memberName) throws LibraryException {
        if (isIssued) {
            throw new LibraryException("Item '" + title + "' is already issued to " + issuedTo + ".");
        }
        this.isIssued = true;
        this.issuedTo = memberName;
    }

    public void returnItem() throws LibraryException {
        if (!isIssued) {
            throw new LibraryException("Item '" + title + "' is not currently issued.");
        }
        this.isIssued = false;
        this.issuedTo = null;
    }

    // Polymorphic method implemented by subclasses
    public abstract String getItemDetails();

    @Override
    public String toString() {
        String status = isIssued ? "Issued to " + issuedTo : "Available";
        return String.format("[%s] %s | %s | Status: %s", id, title, getItemDetails(), status);
    }
}

// Subclass demonstrating Inheritance & Polymorphism
class Book extends LibraryItem {
    private final String author;
    private final String category;

    public Book(String id, String title, String author, String category) {
        super(id, title);
        this.author = author;
        this.category = category;
    }

    @Override
    public String getItemDetails() {
        return "Author: " + author + " | Category: " + category;
    }
}

// Service Layer managing Collections and File Persistence
class LibraryService {
    private final Map<String, LibraryItem> catalog = new HashMap<>();
    private static final String DATA_FILE = "library_catalog.dat";

    @SuppressWarnings("unchecked")
    public LibraryService() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                Map<String, LibraryItem> saved = (Map<String, LibraryItem>) ois.readObject();
                catalog.putAll(saved);
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Starting with fresh catalog.");
            }
        } else {
            seedDefaultBooks();
        }
    }

    private void seedDefaultBooks() {
        addBook(new Book("B101", "Clean Code", "Robert C. Martin", "Software Engineering"));
        addBook(new Book("B102", "Operating System Concepts", "Abraham Silberschatz", "Core CS"));
        addBook(new Book("B103", "Effective Java", "Joshua Bloch", "Programming"));
    }

    public void addBook(Book book) {
        catalog.put(book.getId().toUpperCase(), book);
        saveData();
    }

    public void issueBook(String id, String memberName) throws LibraryException {
        LibraryItem item = getItemById(id);
        item.issue(memberName);
        saveData();
    }

    public void returnBook(String id) throws LibraryException {
        LibraryItem item = getItemById(id);
        item.returnItem();
        saveData();
    }

    public List<LibraryItem> searchByTitle(String keyword) {
        List<LibraryItem> results = new ArrayList<>();
        String query = keyword.toLowerCase();
        for (LibraryItem item : catalog.values()) {
            if (item.getTitle().toLowerCase().contains(query)) {
                results.add(item);
            }
        }
        return results;
    }

    public List<LibraryItem> getAllItems() {
        List<LibraryItem> list = new ArrayList<>(catalog.values());
        list.sort(Comparator.comparing(LibraryItem::getId));
        return list;
    }

    private LibraryItem getItemById(String id) throws LibraryException {
        LibraryItem item = catalog.get(id.toUpperCase());
        if (item == null) {
            throw new LibraryException("No book found with ID: " + id);
        }
        return item;
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(catalog);
        } catch (IOException e) {
            System.out.println("Warning: Could not persist catalog data.");
        }
    }
}

// Entry Point (CLI Controller)
public class LibraryManagementSystem {
    public static void main(String[] args) {
        LibraryService service = new LibraryService();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Library Management System ===");
            System.out.println("1. View All Books");
            System.out.println("2. Add New Book");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. Search Book by Title");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        for (LibraryItem item : service.getAllItems()) {
                            System.out.println(item);
                        }
                        break;
                    case "2":
                        System.out.print("Book ID (e.g., B104): ");
                        String id = scanner.nextLine().trim();
                        System.out.print("Title: ");
                        String title = scanner.nextLine().trim();
                        System.out.print("Author: ");
                        String author = scanner.nextLine().trim();
                        System.out.print("Category: ");
                        String category = scanner.nextLine().trim();
                        service.addBook(new Book(id, title, author, category));
                        System.out.println("Book added successfully.");
                        break;
                    case "3":
                        System.out.print("Enter Book ID to issue: ");
                        String issueId = scanner.nextLine().trim();
                        System.out.print("Enter Member Name: ");
                        String member = scanner.nextLine().trim();
                        service.issueBook(issueId, member);
                        System.out.println("Book issued successfully.");
                        break;
                    case "4":
                        System.out.print("Enter Book ID to return: ");
                        String returnId = scanner.nextLine().trim();
                        service.returnBook(returnId);
                        System.out.println("Book returned successfully.");
                        break;
                    case "5":
                        System.out.print("Enter title keyword: ");
                        String keyword = scanner.nextLine().trim();
                        List<LibraryItem> matches = service.searchByTitle(keyword);
                        if (matches.isEmpty()) {
                            System.out.println("No matching books found.");
                        } else {
                            matches.forEach(System.out::println);
                        }
                        break;
                    case "6":
                        System.out.println("Exiting...");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid option. Please enter 1-6.");
                }
            } catch (LibraryException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
