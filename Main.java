import java.util.Scanner;

class Library {
    private Book[] books = new Book[200];
    private int bookCount = 0;

    private Member[] members = new Member[100];
    private int memberCount = 0;

    public boolean addBook(Book book) {
        if (book == null) {
            System.out.println("Book cannot be empty.");
            return false;
        }
        if (bookCount >= books.length) {
            System.out.println("The library is full.");
            return false;
        }
        if (findBookByID(book.getID()) != null) {
            System.out.println("A book with that ID already exists.");
            return false;
        }

        books[bookCount] = book;
        bookCount++;
        return true;
    }

    public boolean removeBook(int bookID) {
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getID() == bookID) {
                if (!books[i].isAvailable()) {
                    System.out.println("Return the book before removing it.");
                    return false;
                }

                for (int j = i; j < bookCount - 1; j++) {
                    books[j] = books[j + 1];
                }
                bookCount--;
                books[bookCount] = null;
                return true;
            }
        }

        System.out.println("Book not found.");
        return false;
    }

    public boolean registerMember(Member member) {
        if (member == null) {
            System.out.println("Member information is missing.");
            return false;
        }
        if (memberCount >= members.length) {
            System.out.println("The member list is full.");
            return false;
        }
        if (findMemberByID(member.getID()) != null) {
            System.out.println("A member with that ID already exists.");
            return false;
        }

        members[memberCount] = member;
        memberCount++;
        return true;
    }

    public Book findBookByID(int ID) {
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getID() == ID) {
                return books[i];
            }
        }
        return null;
    }

    private Member findMemberByID(int ID) {
        for (int i = 0; i < memberCount; i++) {
            if (members[i].getID() == ID) {
                return members[i];
            }
        }
        return null;
    }

    public void searchBooksByTitle(String title) {
        displaySearchResults(title, 1);
    }

    public void searchBooksByAuthor(String author) {
        displaySearchResults(author, 2);
    }

    public void searchBooksByPublisher(String publisher) {
        displaySearchResults(publisher, 3);
    }

    private void displaySearchResults(String searchText, int searchType) {
        if (searchText == null || searchText.trim().isEmpty()) {
            System.out.println("Enter text to search for.");
            return;
        }

        boolean found = false;
        String searchTerm = searchText.trim().toLowerCase();

        for (int i = 0; i < bookCount; i++) {
            String value;
            if (searchType == 1) {
                value = books[i].getTitle();
            } else if (searchType == 2) {
                value = books[i].getAuthor();
            } else {
                value = books[i].getPublisher();
            }

            if (value.toLowerCase().contains(searchTerm)) {
                books[i].displayDetails();
                System.out.println();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching books found.");
        }
    }

    public boolean issueBook(int bookID, int memberID) {
        Book book = findBookByID(bookID);
        Member member = findMemberByID(memberID);

        if (book == null) {
            System.out.println("Book not found.");
            return false;
        }
        if (member == null) {
            System.out.println("Member not found.");
            return false;
        }
        if (!book.isAvailable()) {
            System.out.println("This book is already issued.");
            return false;
        }
        if (!member.canBorrowMoreBooks()) {
            System.out.println("This member has reached their borrowing limit.");
            return false;
        }

        return member.borrowBook(book);
    }

    public boolean returnBook(int bookID, int memberID) {
        Member member = findMemberByID(memberID);
        if (member == null) {
            System.out.println("Member not found.");
            return false;
        }
        if (!member.returnBook(bookID)) {
            System.out.println("This member does not have that book.");
            return false;
        }
        return true;
    }

    public void displayBooks() {
        if (bookCount == 0) {
            System.out.println("There are no books in the library.");
            return;
        }

        for (int i = 0; i < bookCount; i++) {
            books[i].displayDetails();
            System.out.println();
        }
    }
}

class Book {
    private int ID;
    private String Title;
    private String Author;
    private String Publisher;
    private boolean Available;

    public Book(int ID, String Title, String Author, String Publisher) {
        this.ID = ID;
        this.Title = Title;
        this.Author = Author;
        this.Publisher = Publisher;
        this.Available = true;
    }

    public int getID() {
        return ID;
    }

    public String getTitle() {
        return Title;
    }

    public String getAuthor() {
        return Author;
    }

    public String getPublisher() {
        return Publisher;
    }

    public boolean isAvailable() {
        return Available;
    }

    public void displayDetails() {
        System.out.println("ID: " + ID);
        System.out.println("Title: " + Title);
        System.out.println("Author: " + Author);
        System.out.println("Publisher: " + Publisher);
        System.out.println("Available: " + Available);
    }

    void issue() {
        Available = false;
    }

    void returnBook() {
        Available = true;
    }
}

abstract class Member {
    private int ID;
    private String Name;
    private Book[] borrowedBooks = new Book[5];
    private int borrowedBookCount = 0;

    protected Member(int ID, String Name) {
        this.ID = ID;
        this.Name = Name;
    }

    public int getID() {
        return ID;
    }

    public String getName() {
        return Name;
    }

    public boolean canBorrowMoreBooks() {
        return borrowedBookCount < getBorrowingLimit();
    }

    public boolean borrowBook(Book book) {
        if (book == null || !book.isAvailable() || !canBorrowMoreBooks()) {
            return false;
        }

        borrowedBooks[borrowedBookCount] = book;
        borrowedBookCount++;
        book.issue();
        return true;
    }

    public boolean returnBook(int bookID) {
        for (int i = 0; i < borrowedBookCount; i++) {
            if (borrowedBooks[i].getID() == bookID) {
                borrowedBooks[i].returnBook();

                for (int j = i; j < borrowedBookCount - 1; j++) {
                    borrowedBooks[j] = borrowedBooks[j + 1];
                }

                borrowedBookCount--;
                borrowedBooks[borrowedBookCount] = null;
                return true;
            }
        }
        return false;
    }

    protected abstract int getBorrowingLimit();
}

class StudentMember extends Member {
    public StudentMember(int ID, String name) {
        super(ID, name);
    }

    @Override
    protected int getBorrowingLimit() {
        return 3;
    }
}

class FacultyMember extends Member {
    public FacultyMember(int ID, String name) {
        super(ID, name);
    }

    @Override
    protected int getBorrowingLimit() {
        return 5;
    }
}

public class Main {
    public static void main(String[] args) {
        Library library = new Library();
        Scanner scanner = new Scanner(System.in);

        loadInitialBooks(library);
        library.registerMember(new StudentMember(101, "Aviral Srivasttava"));
        library.registerMember(new FacultyMember(201, "Dr. Manu Shrivastava "));
        library.registerMember(new StudentMember(102, "Utkarsh Jain"));
        library.registerMember(new FacultyMember(202, "Dr. Ajay Kumar"));

        boolean running = true;
        while (running) {
            System.out.println("\n=== Library Management System ===");
            System.out.println("1. Display all books");
            System.out.println("2. Search books");
            System.out.println("3. Issue a book");
            System.out.println("4. Return a book");
            System.out.println("5. Add a book");
            System.out.println("6. Register a member");
            System.out.println("7. Remove a book");
            System.out.println("0. Exit");

            int choice = readInteger(scanner, "Choose an option: ");
            switch (choice) {
                case 1:
                    library.displayBooks();
                    break;
                case 2:
                    searchBooksUsingScanner(library, scanner);
                    break;
                case 3: {
                    int bookID = readInteger(scanner, "Enter book ID: ");
                    int memberID = readInteger(scanner, "Enter member ID: ");
                    if (library.issueBook(bookID, memberID)) {
                        System.out.println("Book issued successfully.");
                    }
                    break;
                }
                case 4: {
                    int bookID = readInteger(scanner, "Enter book ID: ");
                    int memberID = readInteger(scanner, "Enter member ID: ");
                    if (library.returnBook(bookID, memberID)) {
                        System.out.println("Book returned successfully.");
                    }
                    break;
                }
                case 5:
                    addBookUsingScanner(library, scanner);
                    break;
                case 6:
                    registerMemberUsingScanner(library, scanner);
                    break;
                case 7: {
                    int bookID = readInteger(scanner, "Enter book ID to remove: ");
                    if (library.removeBook(bookID)) {
                        System.out.println("Book removed successfully.");
                    }
                    break;
                }
                case 0:
                    running = false;
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid option. Please choose one of the listed options.");
            }
        }

        scanner.close();
    }

    private static void loadInitialBooks(Library library) {
        library.addBook(new Book(1, "Sense and Sensibility", "Jane Austen", "Penguin Classics"));
        library.addBook(new Book(2, "Pride and Prejudice", "Jane Austen", "Penguin Classics"));
        library.addBook(new Book(3, "Mansfield Park", "Jane Austen", "Penguin Classics"));
        library.addBook(new Book(4, "Emma", "Jane Austen", "Penguin Classics"));
        library.addBook(new Book(5, "Northanger Abbey", "Jane Austen", "Penguin Classics"));
        library.addBook(new Book(6, "The Pickwick Papers", "Charles Dickens", "Penguin Classics"));
        library.addBook(new Book(7, "Oliver Twist", "Charles Dickens", "Penguin Classics"));
        library.addBook(new Book(8, "Nicholas Nickleby", "Charles Dickens", "Penguin Classics"));
        library.addBook(new Book(9, "David Copperfield", "Charles Dickens", "Penguin Classics"));
        library.addBook(new Book(10, "Great Expectations", "Charles Dickens", "Penguin Classics"));
        library.addBook(new Book(11, "Adam Bede", "George Eliot", "Penguin Classics"));
        library.addBook(new Book(12, "The Mill on the Floss", "George Eliot", "Penguin Classics"));
        library.addBook(new Book(13, "Silas Marner", "George Eliot", "Penguin Classics"));
        library.addBook(new Book(14, "Middlemarch", "George Eliot", "Penguin Classics"));
        library.addBook(new Book(15, "Daniel Deronda", "George Eliot", "Penguin Classics"));
        library.addBook(new Book(16, "Far from the Madding Crowd", "Thomas Hardy", "Penguin Classics"));
        library.addBook(new Book(17, "The Return of the Native", "Thomas Hardy", "Penguin Classics"));
        library.addBook(new Book(18, "The Mayor of Casterbridge", "Thomas Hardy", "Penguin Classics"));
        library.addBook(new Book(19, "Tess of the d\u2019Urbervilles", "Thomas Hardy", "Penguin Classics"));
        library.addBook(new Book(20, "Jude the Obscure", "Thomas Hardy", "Penguin Classics"));
        library.addBook(new Book(21, "The Voyage Out", "Virginia Woolf", "Hogarth Press"));
        library.addBook(new Book(22, "Night and Day", "Virginia Woolf", "Hogarth Press"));
        library.addBook(new Book(23, "Jacob\u2019s Room", "Virginia Woolf", "Hogarth Press"));
        library.addBook(new Book(24, "Mrs Dalloway", "Virginia Woolf", "Hogarth Press"));
        library.addBook(new Book(25, "To the Lighthouse", "Virginia Woolf", "Hogarth Press"));
        library.addBook(new Book(26, "The Mysterious Affair at Styles", "Agatha Christie", "HarperCollins"));
        library.addBook(new Book(27, "The Murder of Roger Ackroyd", "Agatha Christie", "HarperCollins"));
        library.addBook(new Book(28, "Murder on the Orient Express", "Agatha Christie", "HarperCollins"));
        library.addBook(new Book(29, "And Then There Were None", "Agatha Christie", "HarperCollins"));
        library.addBook(new Book(30, "The ABC Murders", "Agatha Christie", "HarperCollins"));
        library.addBook(new Book(31, "The Hobbit", "J.R.R. Tolkien", "HarperCollins"));
        library.addBook(new Book(32, "The Fellowship of the Ring", "J.R.R. Tolkien", "HarperCollins"));
        library.addBook(new Book(33, "The Two Towers", "J.R.R. Tolkien", "HarperCollins"));
        library.addBook(new Book(34, "The Return of the King", "J.R.R. Tolkien", "HarperCollins"));
        library.addBook(new Book(35, "The Silmarillion", "J.R.R. Tolkien", "HarperCollins"));
        library.addBook(new Book(36, "The Lion, the Witch and the Wardrobe", "C.S. Lewis", "HarperCollins"));
        library.addBook(new Book(37, "Prince Caspian", "C.S. Lewis", "HarperCollins"));
        library.addBook(new Book(38, "The Voyage of the Dawn Treader", "C.S. Lewis", "HarperCollins"));
        library.addBook(new Book(39, "The Silver Chair", "C.S. Lewis", "HarperCollins"));
        library.addBook(new Book(40, "The Last Battle", "C.S. Lewis", "HarperCollins"));
        library.addBook(new Book(41, "The Sun Also Rises", "Ernest Hemingway", "Scribner"));
        library.addBook(new Book(42, "A Farewell to Arms", "Ernest Hemingway", "Scribner"));
        library.addBook(new Book(43, "For Whom the Bell Tolls", "Ernest Hemingway", "Scribner"));
        library.addBook(new Book(44, "The Old Man and the Sea", "Ernest Hemingway", "Scribner"));
        library.addBook(new Book(45, "To Have and Have Not", "Ernest Hemingway", "Scribner"));
        library.addBook(new Book(46, "This Side of Paradise", "F. Scott Fitzgerald", "Scribner"));
        library.addBook(new Book(47, "The Beautiful and Damned", "F. Scott Fitzgerald", "Scribner"));
        library.addBook(new Book(48, "The Great Gatsby", "F. Scott Fitzgerald", "Scribner"));
        library.addBook(new Book(49, "Tender Is the Night", "F. Scott Fitzgerald", "Scribner"));
        library.addBook(new Book(50, "The Last Tycoon", "F. Scott Fitzgerald", "Scribner"));
    }

    private static int readInteger(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static void searchBooksUsingScanner(Library library, Scanner scanner) {
        System.out.println("\nSearch by:");
        System.out.println("1. Title");
        System.out.println("2. Author");
        System.out.println("3. Publisher");
        System.out.println("0. Back to main menu");

        int choice = readInteger(scanner, "Choose an option: ");
        if (choice == 0) {
            return;
        }
        if (choice < 1 || choice > 3) {
            System.out.println("Invalid search option.");
            return;
        }

        System.out.print("Enter search text: ");
        String searchText = scanner.nextLine();
        if (choice == 1) {
            library.searchBooksByTitle(searchText);
        } else if (choice == 2) {
            library.searchBooksByAuthor(searchText);
        } else {
            library.searchBooksByPublisher(searchText);
        }
    }

    private static void addBookUsingScanner(Library library, Scanner scanner) {
        int bookID = readInteger(scanner, "Enter new book ID: ");
        System.out.print("Enter title: ");
        String title = scanner.nextLine();
        System.out.print("Enter author: ");
        String author = scanner.nextLine();
        System.out.print("Enter publisher: ");
        String publisher = scanner.nextLine();

        if (library.addBook(new Book(bookID, title, author, publisher))) {
            System.out.println("Book added successfully.");
        }
    }

    private static void registerMemberUsingScanner(Library library, Scanner scanner) {
        int memberID = readInteger(scanner, "Enter new member ID: ");
        System.out.print("Enter member name: ");
        String name = scanner.nextLine();
        System.out.print("Member type (S for student, F for faculty): ");
        String memberType = scanner.nextLine().trim();

        Member member;
        if (memberType.equalsIgnoreCase("S")) {
            member = new StudentMember(memberID, name);
        } else if (memberType.equalsIgnoreCase("F")) {
            member = new FacultyMember(memberID, name);
        } else {
            System.out.println("Enter S or F for member type.");
            return;
        }

        if (library.registerMember(member)) {
            System.out.println("Member registered successfully.");
        }
    }
}
