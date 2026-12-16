package data;

import model.ActivityLog;
import model.Admin;
import model.Book;
import model.BorrowRecord;
import model.BorrowingPolicy;
import model.ClearanceHold;
import model.DamageFee;
import model.Librarian;
import model.ServiceSession;
import model.Student;
import model.User;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// In-memory Library store (No database: all data lives in ArrayLists and Java objects)
public class Library {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final ArrayList<Admin> admins = new ArrayList<>();
    private final ArrayList<Librarian> librarians = new ArrayList<>();
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<BorrowRecord> borrowRecords = new ArrayList<>();   // active loans only
    private final ArrayList<ActivityLog> activities = new ArrayList<>();
    private final ArrayList<ClearanceHold> holds = new ArrayList<>();
    private final ArrayList<DamageFee> fees = new ArrayList<>();
    private final BorrowingPolicy policy = new BorrowingPolicy(7, 3, 2);
    private int librarianCounter = 1;

    public Library() {
        seedData();
        trackOverdue();
    }

    public ArrayList<Admin> getAdmins() { return admins; }
    public ArrayList<Librarian> getLibrarians() { return librarians; }
    public ArrayList<Student> getStudents() { return students; }
    public ArrayList<Book> getBooks() { return books; }
    public ArrayList<BorrowRecord> getBorrowRecords() { return borrowRecords; }
    public ArrayList<ActivityLog> getActivities() { return activities; }
    public ArrayList<ClearanceHold> getHolds() { return holds; }
    public ArrayList<DamageFee> getFees() { return fees; }
    public BorrowingPolicy getPolicy() { return policy; }

    public User authenticate(String username, String password) {
        for (Admin a : admins) {
            if (a.login(username, password)) return a;
        }
        for (Librarian l : librarians) {
            if (l.login(username, password)) return l;
        }
        return null;   // Students have no login: the Librarian records their transactions
    }

    // ===================== Books (Add / edit / remove) =====================

    public Book findByIsbn(String isbn) {
        if (isbn == null) return null;
        String target = isbn.trim();
        for (Book b : books) {
            if (b.getIsbn().equalsIgnoreCase(target)) return b;
        }
        return null;
    }

    public void addBook(User actor, String isbn, String title, String author) {
        if (isEmpty(isbn) || isEmpty(title) || isEmpty(author)) {
            throw new IllegalArgumentException("ISBN, Title, and Author are required.");
        }
        if (findByIsbn(isbn) != null) {
            throw new IllegalArgumentException("A book with ISBN '" + isbn.trim() + "' already exists.");
        }
        Book b = new Book(isbn.trim(), title.trim(), author.trim());
        books.add(0, b);
        log(actor.getName() + " added " + b.getTitle(), actorLabel(actor));
    }

    public void updateBookByIsbn(User actor, String isbn, String newTitle, String newAuthor) {
        Book b = findByIsbn(isbn);
        if (b == null) {
            throw new IllegalArgumentException("Book with ISBN '" + isbn + "' not found.");
        }
        if (isEmpty(newTitle) && isEmpty(newAuthor)) {
            throw new IllegalArgumentException("Enter a new Title or Author to update.");
        }
        b.updateDetails(newTitle, newAuthor);
        log(actor.getName() + " updated " + b.getTitle(), actorLabel(actor));
    }

    public void removeBookByIsbn(User actor, String isbn) {
        Book b = findByIsbn(isbn);
        if (b == null) {
            throw new IllegalArgumentException("Book with ISBN '" + isbn + "' not found.");
        }
        if (!b.isAvailable()) {
            throw new IllegalStateException("A borrowed book can't be removed until it is returned.");
        }
        books.remove(b);
        log(actor.getName() + " removed " + b.getTitle(), actorLabel(actor));
    }

    // Method Overloading #1: case-insensitive search by title
    public ArrayList<Book> searchByTitle(String titleQuery) {
        return searchByTitle(titleQuery, "All");
    }

    // Method Overloading #2: case-insensitive search by title + status filter ("All", "Available", "Borrowed")
    public ArrayList<Book> searchByTitle(String titleQuery, String statusFilter) {
        String q = titleQuery == null ? "" : titleQuery.trim().toLowerCase();
        String filter = statusFilter == null ? "All" : statusFilter.trim();
        ArrayList<Book> result = new ArrayList<>();
        for (Book b : books) {
            if ("Available".equalsIgnoreCase(filter) && !b.isAvailable()) continue;
            if ("Borrowed".equalsIgnoreCase(filter) && b.isAvailable()) continue;
            if (q.isEmpty() || b.getTitle().toLowerCase().contains(q)) {
                result.add(b);
            }
        }
        return result;
    }

    // ===================== Students (Register / search / update) =====================

    public Student registerStudent(User actor, String name, String studentId, String course, String yearLevel) {
        if (isEmpty(name) || isEmpty(studentId)) {
            throw new IllegalArgumentException("Name and Student ID are required.");
        }
        if (!isValidStudentId(studentId.trim())) {
            throw new IllegalArgumentException("Student ID must look like 241-00001, 251-00001 or 261-00001.");
        }
        if (findStudent(studentId) != null) {
            throw new IllegalArgumentException("Student ID '" + studentId.trim() + "' is already registered.");
        }
        Student m = new Student(studentId.trim(), name.trim(), clean(course), clean(yearLevel));
        students.add(m);
        log(actor.getName() + " registered " + m.getName(), actorLabel(actor));
        return m;
    }

    public void updateStudent(User actor, Student m, String name, String course, String yearLevel) {
        if (isEmpty(name)) {
            throw new IllegalArgumentException("Student name is required.");
        }
        m.setName(name.trim());
        m.setCourse(clean(course));
        m.setYearLevel(clean(yearLevel));
        log(actor.getName() + " updated record of " + m.getName(), actorLabel(actor));
    }

    public Student findStudent(String studentId) {
        if (studentId == null) return null;
        for (Student m : students) {
            if (m.getStudentId().equalsIgnoreCase(studentId.trim())) return m;
        }
        return null;
    }

    public ArrayList<Student> searchStudents(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        ArrayList<Student> result = new ArrayList<>();
        for (Student m : students) {
            if (q.isEmpty()
                    || m.getName().toLowerCase().contains(q)
                    || m.getStudentId().toLowerCase().contains(q)
                    || m.getCourse().toLowerCase().contains(q)) {
                result.add(m);
            }
        }
        return result;
    }

    // "Cleared" or "Blocked"
    public String getClearanceStatus(Student m) {
        return getActiveHold(m) != null ? "Blocked" : "Cleared";
    }

    // ===================== Borrowing (Issue book / Check availability) =====================

    // Method Overloading #1: the student borrows the book today
    public BorrowRecord borrowBook(User actor, Student student, Book book) {
        return borrowBook(actor, student, book, LocalDate.now());
    }

    // Method Overloading #2: the Librarian types the date the student borrowed the book at the desk
    public BorrowRecord borrowBook(User actor, Student student, Book book, LocalDate borrowDate) {
        if (student == null || book == null) {
            throw new IllegalArgumentException("Student and Book are required.");
        }
        if (borrowDate == null || borrowDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Borrow date can't be in the future.");
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("'" + book.getTitle() + "' is already borrowed.");
        }
        // Figure 3: Verify record and holds -> Eligible?
        if (getActiveHold(student) != null) {
            throw new IllegalStateException("Request denied: " + student.getName()
                    + "'s clearance is blocked because of an overdue book.");
        }
        if (getUnpaidFeeTotal(student) > 0) {
            throw new IllegalStateException("Request denied: " + student.getName() + " has an unpaid damage fee.");
        }
        if (getLoansOfStudent(student).size() >= policy.getMaxBooks()) {
            throw new IllegalStateException("Request denied: the limit is " + policy.getMaxBooks() + " books per student.");
        }

        // Record loan, set due date
        book.setAvailable(false);
        LocalDate due = borrowDate.plusDays(policy.getLoanDays());
        BorrowRecord rec = new BorrowRecord(student, book, borrowDate, due);
        borrowRecords.add(0, rec);
        log(actor.getName() + " issued " + book.getTitle() + " to " + student.getName(), actorLabel(actor));
        return rec;
    }

    public ArrayList<BorrowRecord> searchBorrowed(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        ArrayList<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : borrowRecords) {
            if (q.isEmpty()
                    || r.getStudent().getName().toLowerCase().contains(q)
                    || r.getStudent().getStudentId().toLowerCase().contains(q)
                    || r.getBook().getTitle().toLowerCase().contains(q)) {
                result.add(r);
            }
        }
        return result;
    }

    public ArrayList<BorrowRecord> getLoansOfStudent(Student student) {
        ArrayList<BorrowRecord> list = new ArrayList<>();
        for (BorrowRecord r : borrowRecords) {
            if (r.getStudent() == student) {
                list.add(r);
            }
        }
        return list;
    }

    public BorrowRecord findActiveRecord(Book book) {
        for (BorrowRecord r : borrowRecords) {
            if (r.getBook() == book) return r;
        }
        return null;
    }

    // ===================== Returns (Process return / Inspect / Damage fee) =====================

    // Method Overloading #1: quick return, book in good condition
    public void returnBook(Book book, User actor) {
        processReturn(book, actor, "Good", "", 0);
    }

    // Method Overloading #2: full return with inspection (Figure 3: Accept -> Inspect -> Damaged? -> Collect fee)
    public DamageFee processReturn(Book book, User actor, String condition, String damageNotes, double feeAmount) {
        if (book == null || book.isAvailable()) {
            throw new IllegalStateException("This book is not currently borrowed.");
        }
        BorrowRecord rec = findActiveRecord(book);
        DamageFee fee = null;
        if ("Damaged".equals(condition)) {
            fee = new DamageFee(String.format("F%03d", fees.size() + 1), rec, clean(damageNotes), feeAmount);
        }

        // Close loan, mark available
        rec.markReturned(condition);
        borrowRecords.remove(rec);
        book.setAvailable(true);
        log(actor.getName() + " returned " + book.getTitle(), actorLabel(actor));

        if (fee != null) {
            fees.add(0, fee);
            log("Damage fee recorded for " + rec.getStudent().getName(), actorLabel(actor));
        }
        return fee;
    }

    public void markFeePaid(User actor, DamageFee fee) {
        if (fee.isPaid()) {
            throw new IllegalStateException("This fee is already paid.");
        }
        fee.markPaid();
        log(actor.getName() + " collected fee from " + fee.getRecord().getStudent().getName(), actorLabel(actor));
    }

    public double getUnpaidFeeTotal(Student m) {
        double total = 0;
        for (DamageFee f : fees) {
            if (!f.isPaid() && f.getRecord().getStudent() == m) total += f.getAmount();
        }
        return total;
    }

    // ===================== Overdue + Clearance hold + Service hours =====================

    // Figure 3: Overdue? -> Block clearance. Returns how many new holds were made.
    public int trackOverdue() {
        int newHolds = 0;
        for (BorrowRecord r : borrowRecords) {
            if (r.isOverdue() && getActiveHold(r.getStudent()) == null) {
                int hours = r.getDaysOverdue() * policy.getServiceHoursPerDay();
                ClearanceHold hold = new ClearanceHold(String.format("H%03d", holds.size() + 1),
                        r.getStudent(), r, hours);
                holds.add(0, hold);
                log("Clearance blocked for " + r.getStudent().getName(), "System - overdue book");
                newHolds++;
            }
        }
        return newHolds;
    }

    public ArrayList<BorrowRecord> getOverdueRecords() {
        ArrayList<BorrowRecord> list = new ArrayList<>();
        for (BorrowRecord r : borrowRecords) {
            if (r.isOverdue()) list.add(r);
        }
        return list;
    }

    public ClearanceHold getActiveHold(Student m) {
        for (ClearanceHold h : holds) {
            if (h.getStudent() == m && h.isBlocked()) return h;
        }
        return null;
    }

    public void assignServiceHours(User actor, ClearanceHold hold, int requiredHours) {
        hold.setRequiredHours(requiredHours);
        log(actor.getName() + " assigned " + requiredHours + " hrs to " + hold.getStudent().getName(), actorLabel(actor));
    }

    public void logServiceHours(User actor, ClearanceHold hold, int hours) {
        if (!hold.isBlocked()) {
            throw new IllegalStateException("This clearance is already cleared.");
        }
        if (hours < 1) {
            throw new IllegalArgumentException("Hours rendered must be 1 or higher.");
        }
        ServiceSession s = new ServiceSession(String.format("S%03d", hold.getSessions().size() + 1),
                LocalDate.now().format(DATE_FMT), hours);
        s.verify(actor.getName());
        hold.addSession(s);
        log(actor.getName() + " logged " + hours + " hrs for " + hold.getStudent().getName(), actorLabel(actor));
    }

    public void unblockClearance(User actor, ClearanceHold hold) {
        if (!hold.isBlocked()) {
            throw new IllegalStateException("This clearance is already cleared.");
        }
        if (!getOverdueRecordsFor(hold.getStudent()).isEmpty()) {
            throw new IllegalStateException(hold.getStudent().getName() + " must return the overdue book first.");
        }
        hold.unblock();
        log(actor.getName() + " unblocked clearance of " + hold.getStudent().getName(), actorLabel(actor));
    }

    private ArrayList<BorrowRecord> getOverdueRecordsFor(Student m) {
        ArrayList<BorrowRecord> list = new ArrayList<>();
        for (BorrowRecord r : getOverdueRecords()) {
            if (r.getStudent() == m) list.add(r);
        }
        return list;
    }

    // ===================== Admin: librarians, rules, reports, backup =====================

    // The username is made from the name: "Lea Santos" -> lea.santos
    public Librarian addLibrarian(Admin actor, String name, String password) {
        if (isEmpty(name) || isEmpty(password)) {
            throw new IllegalArgumentException("Name and Password are required.");
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Enter the first name and last name (e.g. Lea Santos).");
        }
        String username = makeUsername(name);
        if (usernameTaken(username)) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }
        librarianCounter++;
        Librarian l = new Librarian(String.format("L%03d", librarianCounter), name.trim(), username,
                password, String.format("E%03d", librarianCounter));
        librarians.add(l);
        log(actor.getName() + " added librarian " + l.getName(), actorLabel(actor));
        return l;
    }

    public void removeLibrarian(Admin actor, Librarian l) {
        librarians.remove(l);
        log(actor.getName() + " removed librarian " + l.getName(), actorLabel(actor));
    }

    public void updateBorrowingRules(Admin actor, int loanDays, int maxBooks, int serviceHoursPerDay) {
        policy.updatePolicy(loanDays, maxBooks, serviceHoursPerDay);
        log(actor.getName() + " updated borrowing rules", actorLabel(actor));
    }

    public String generateReport() {
        int blocked = 0;
        for (Student m : students) {
            if (getActiveHold(m) != null) blocked++;
        }
        double unpaid = 0, collected = 0;
        for (DamageFee f : fees) {
            if (f.isPaid()) collected += f.getAmount(); else unpaid += f.getAmount();
        }
        int hoursLogged = 0;
        for (ClearanceHold h : holds) {
            hoursLogged += h.getHoursRendered();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("CAMPUS LIBRARY REPORT - ").append(LocalDate.now().format(DATE_FMT)).append("\n\n");
        sb.append("Books        : ").append(getTotalBookCount()).append(" total, ")
                .append(getAvailableBookCount()).append(" available, ")
                .append(getBorrowedBookCount()).append(" borrowed\n");
        sb.append("Overdue      : ").append(getOverdueRecords().size()).append(" loan(s)\n");
        sb.append("Students     : ").append(students.size()).append(" registered, ")
                .append(blocked).append(" blocked clearance\n");
        sb.append("Librarians   : ").append(librarians.size()).append("\n");
        sb.append("Damage fees  : ").append(peso(unpaid)).append(" unpaid, ")
                .append(peso(collected)).append(" collected\n");
        sb.append("Service hours: ").append(hoursLogged).append(" hrs logged\n");
        sb.append("Rules        : ").append(policy).append("\n");

        sb.append("\nOVERDUE BOOKS\n");
        if (getOverdueRecords().isEmpty()) sb.append("  none\n");
        for (BorrowRecord r : getOverdueRecords()) {
            sb.append("  - ").append(r.getBook().getTitle()).append(" | ").append(r.getStudent().getName())
                    .append(" | due ").append(r.getDueDateText())
                    .append(" (").append(r.getDaysOverdue()).append(" day/s late)\n");
        }
        return sb.toString();
    }

    // Writes all records to a text file inside the "backup" folder. Returns the file path.
    public String backupData(Admin actor) {
        File folder = new File("backup");
        folder.mkdirs();
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        File file = new File(folder, "library-backup-" + stamp + ".txt");

        try (FileWriter w = new FileWriter(file)) {
            w.write("# BOOKS: isbn | title | author | status\n");
            for (Book b : books) {
                w.write(b.getIsbn() + " | " + b.getTitle() + " | " + b.getAuthor() + " | " + b.getStatus() + "\n");
            }
            w.write("\n# STUDENTS: studentId | name | course | year | clearance\n");
            for (Student m : students) {
                w.write(m.getStudentId() + " | " + m.getName() + " | " + m.getCourse() + " | "
                        + m.getYearLevel() + " | " + getClearanceStatus(m) + "\n");
            }
            w.write("\n# LOANS: studentId | isbn | borrowed | due\n");
            for (BorrowRecord r : borrowRecords) {
                w.write(r.getStudent().getStudentId() + " | " + r.getBook().getIsbn() + " | "
                        + r.getBorrowDateText() + " | " + r.getDueDateText() + "\n");
            }
            w.write("\n# LIBRARIANS: employeeId | name | username\n");
            for (Librarian l : librarians) {
                w.write(l.getEmployeeId() + " | " + l.getName() + " | " + l.getUsername() + "\n");
            }
            w.write("\n# RULES\n" + policy + "\n");
        } catch (IOException ex) {
            throw new IllegalStateException("Backup failed: " + ex.getMessage());
        }
        log(actor.getName() + " backed up library data", actorLabel(actor));
        return file.getAbsolutePath();
    }

    // ===================== Counts =====================

    public int getTotalBookCount() {
        return books.size();
    }

    public int getAvailableBookCount() {
        int count = 0;
        for (Book b : books) {
            if (b.isAvailable()) count++;
        }
        return count;
    }

    public int getBorrowedBookCount() {
        return books.size() - getAvailableBookCount();
    }

    // ===================== Helpers =====================

    public static String peso(double amount) {
        return String.format("PHP %,.2f", amount);
    }

    // Student ID format: 241-00000, 251-00000 or 261-00000
    public static final String[] STUDENT_ID_PREFIXES = {"241", "251", "261"};

    public static boolean isValidStudentId(String id) {
        if (id == null || !id.matches("\\d{3}-\\d{5}")) return false;  // 3 digits, dash, 5 digits
        for (String prefix : STUDENT_ID_PREFIXES) {
            if (id.startsWith(prefix + "-")) return true;
        }
        return false;
    }

    // Username = firstname.lastname (first and last word of the name, lowercase)
    public static String makeUsername(String fullName) {
        String[] parts = fullName.trim().toLowerCase().split("\\s+");
        return parts[0] + "." + parts[parts.length - 1];
    }

    private boolean usernameTaken(String username) {
        String u = username.trim();
        for (Admin a : admins) if (a.getUsername().equalsIgnoreCase(u)) return true;
        for (Librarian l : librarians) if (l.getUsername().equalsIgnoreCase(u)) return true;
        return false;
    }

    private String actorLabel(User u) {
        if (u instanceof Librarian) return "Librarian " + ((Librarian) u).getEmployeeId();
        return u.getRole() + " " + u.getUserId();
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    private void log(String message, String actorInfo) {
        activities.add(0, new ActivityLog(message, actorInfo));
    }

    // Adds a loan that started some days ago (used only for demo data)
    private void seedLoan(Student m, Book b, int daysAgo) {
        LocalDate borrowed = LocalDate.now().minusDays(daysAgo);
        b.setAvailable(false);
        borrowRecords.add(new BorrowRecord(m, b, borrowed, borrowed.plusDays(policy.getLoanDays())));
    }

    private void seedData() {
        Admin alice = new Admin("A001", "Alice Garcia", "alice.garcia", "admin123", "University Librarian");
        admins.add(alice);

        librarians.add(new Librarian("L001", "Carlo Reyes", "carlo.reyes", "librarian123", "E001"));

        Student bob = new Student("251-00001", "Bob", "BSCS", "2");
        Student maria = new Student("241-00001", "Maria Santos", "BSIT", "3");
        Student juan = new Student("261-00001", "Juan Dela Cruz", "BSCS", "1");
        students.add(bob);
        students.add(maria);
        students.add(juan);

        Book b1 = new Book("101", "Noli Me Tangere", "Jose Rizal");
        Book b2 = new Book("103", "Pride and Prejudice", "Jane Austen");
        Book b3 = new Book("104", "To Kill a Mockingbird", "Harper Lee");
        Book b4 = new Book("108", "Clean Code", "Robert C. Martin");
        Book b5 = new Book("109", "Introduction to Algorithms", "Thomas H. Cormen et al.");
        Book b6 = new Book("111", "The Alchemist", "Paulo Coelho");
        Book b7 = new Book("112", "Frankenstein", "Mary Shelley");
        Book b8 = new Book("113", "The Old Man and the Sea", "Ernest Hemingway");
        Book b9 = new Book("114", "Operating System Concepts", "Abraham Silberschatz et al.");
        Book b10 = new Book("115", "Design Patterns", "Erich Gamma et al.");

        books.add(b1); books.add(b2); books.add(b3); books.add(b4); books.add(b5);
        books.add(b6); books.add(b7); books.add(b8); books.add(b9); books.add(b10);

        // 3 borrowed books: Juan's loan is already overdue (borrowed 9 days ago, 7-day loan)
        seedLoan(bob, b6, 2);
        seedLoan(maria, b1, 3);
        seedLoan(juan, b4, 9);

        // Seed Recent Activity feed
        activities.add(new ActivityLog("Carlo issued The Alchemist to Bob", "Librarian E001"));
        activities.add(new ActivityLog("Alice updated Noli Me Tangere", "Admin A001"));
        activities.add(new ActivityLog("Alice added Clean Code", "Admin A001"));
        activities.add(new ActivityLog("Alice added Design Patterns", "Admin A001"));
    }
}
