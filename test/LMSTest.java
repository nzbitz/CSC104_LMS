import data.Library;
import model.Admin;
import model.Book;
import model.BorrowRecord;
import model.ClearanceHold;
import model.Librarian;
import model.Student;

import java.time.LocalDate;
import java.util.ArrayList;

public class LMSTest {
    public static void main(String[] args) {
        Library lib = new Library();

        // 1. Staff login + Inheritance + @Override (students have no login)
        Admin alice = (Admin) lib.authenticate("alice.garcia", "admin123");
        Librarian carlo = (Librarian) lib.authenticate("carlo.reyes", "librarian123");
        check(alice != null && "Admin".equals(alice.getRole()), "Admin login & @Override getRole");
        check(carlo != null && "Librarian".equals(carlo.getRole()), "Librarian login & @Override getRole");
        check(alice.displayInfo().contains("University Librarian"), "Admin displayInfo uses super");
        check(carlo.displayInfo().contains("E001"), "Librarian displayInfo uses super");
        check(lib.authenticate("ALICE.GARCIA", "admin123") == alice, "Case-insensitive username login");
        check(lib.authenticate("alice.garcia", "wrong") == null, "Wrong password rejected");
        check(lib.authenticate("bob", "member123") == null, "Students can't log in");

        // 2. Case-insensitive title search (Overloaded)
        ArrayList<Book> found = carlo.searchBook(lib, "noli me");
        check(found.size() == 1 && "101".equals(found.get(0).getIsbn()), "Case-insensitive title search");
        check(lib.searchByTitle("", "Available").size() == 7, "Available count = 7 initially");
        check(lib.searchByTitle("", "Borrowed").size() == 3, "Borrowed count = 3 initially");

        // 3. Admin Add, Update by ISBN (Overloaded), Remove available, Reject remove borrowed
        alice.addBook(lib, "999", "Java OOP Guide", "Nicole & Wendell");
        Book added = lib.findByIsbn("999");
        check(added != null && added.isAvailable(), "Admin added book");
        alice.updateBook(lib, "999", "Java OOP Lecture 6");
        check("Java OOP Lecture 6".equals(added.getTitle()), "Overloaded updateBook(title)");
        alice.updateBook(lib, "999", "Java OOP Mastery", "CSU CCIS");
        check("Java OOP Mastery".equals(added.getTitle()) && "CSU CCIS".equals(added.getAuthor()),
                "Overloaded updateBook(title, author)");
        check(denied(() -> alice.removeBook(lib, "101")), "Borrowed book cannot be removed");
        alice.removeBook(lib, "999");
        check(lib.findByIsbn("999") == null, "Available book removed");

        // 4. Librarian issues a book at the desk (today, and with a typed borrow date) -> returns it
        Student bob = lib.findStudent("251-00001");
        Book frank = lib.findByIsbn("112");
        BorrowRecord rec = carlo.issueBook(lib, bob, frank);
        check(!frank.isAvailable() && rec.getBorrowDate().equals(LocalDate.now()), "Issue book today");
        carlo.processReturn(lib, frank);
        check(frank.isAvailable(), "Book returned and Available again");

        LocalDate twoDaysAgo = LocalDate.now().minusDays(2);
        BorrowRecord late = carlo.issueBook(lib, bob, frank, twoDaysAgo);
        check(late.getBorrowDate().equals(twoDaysAgo)
                && late.getDueDate().equals(twoDaysAgo.plusDays(lib.getPolicy().getLoanDays())), "Issue book with borrow date");
        check(denied(() -> carlo.issueBook(lib, bob, lib.findByIsbn("113"), LocalDate.now().plusDays(1))),
                "Future borrow date rejected");
        lib.returnBook(frank, carlo);

        // 5. Register / Search / Update student record
        Student ana = carlo.registerStudent(lib, "Ana Cruz", "251-00002", "BSIT", "2");
        check(lib.findStudent("251-00002") == ana, "Register student");
        check(denied(() -> carlo.registerStudent(lib, "Copy", "251-00002", "BSIT", "1")), "Duplicate student ID rejected");
        check(denied(() -> carlo.registerStudent(lib, "Bad", "M004", "BSIT", "1")), "Old ID format rejected");
        check(denied(() -> carlo.registerStudent(lib, "Bad", "271-00001", "BSIT", "1")), "Unknown ID prefix rejected");
        check(denied(() -> carlo.registerStudent(lib, "Bad", "241-0001", "BSIT", "1")), "ID needs 5 digits after the dash");
        check(lib.searchStudents("ana").size() == 1, "Search student record");
        lib.updateStudent(carlo, ana, "Ana M. Cruz", "BSCS", "3");
        check("BSCS".equals(ana.getCourse()) && "Ana M. Cruz".equals(ana.getName()), "Update student record");

        // 6. Overdue -> clearance blocked (seed: Juan's Clean Code is overdue)
        Student juan = lib.findStudent("261-00001");
        ClearanceHold hold = lib.getActiveHold(juan);
        check(hold != null && hold.isBlocked(), "Overdue loan blocks clearance");
        check(denied(() -> carlo.issueBook(lib, juan, lib.findByIsbn("103"))), "Blocked student can't borrow");

        // 7. Process return with inspection + damage fee
        Book cleanCode = lib.findByIsbn("108");
        carlo.processReturn(lib, cleanCode, "Torn cover", 150);
        check(cleanCode.isAvailable() && lib.getUnpaidFeeTotal(juan) == 150, "Damaged return records fee");
        check(hold.isBlocked(), "Hold stays after return until hours are met");

        // 8. Service hours -> Hours met? -> Unblock clearance
        check(denied(() -> lib.unblockClearance(carlo, hold)), "Can't unblock before hours are met");
        carlo.logServiceHours(lib, hold, hold.getRequiredHours());
        check(hold.canUnblock(), "Hours met");
        lib.unblockClearance(carlo, hold);
        check(!hold.isBlocked() && "Cleared".equals(lib.getClearanceStatus(juan)), "Clearance unblocked");
        check(denied(() -> carlo.issueBook(lib, juan, lib.findByIsbn("103"))), "Unpaid fee still blocks borrowing");
        lib.markFeePaid(carlo, lib.getFees().get(0));
        carlo.issueBook(lib, juan, lib.findByIsbn("103"));
        check(!lib.findByIsbn("103").isAvailable(), "Eligible student can borrow again");

        // 9. Admin: borrowing rules, librarians, report
        alice.setBorrowingRules(lib, 14, 2, 3);
        check(lib.getPolicy().getLoanDays() == 14 && lib.getPolicy().getMaxBooks() == 2, "Admin sets borrowing rules");
        Librarian newLib = alice.addLibrarian(lib, "Lea Santos", "lib123");
        check("lea.santos".equals(newLib.getUsername()), "Username is firstname.lastname");
        check(lib.authenticate("lea.santos", "lib123") == newLib, "Admin adds librarian");
        check(denied(() -> alice.addLibrarian(lib, "Lea", "x")), "Librarian needs first and last name");
        alice.removeLibrarian(lib, newLib);
        check(lib.authenticate("lea.santos", "lib123") == null, "Admin removes librarian");
        check(alice.generateReport(lib).contains("CAMPUS LIBRARY REPORT"), "Admin generates report");

        System.out.println("ALL LMS TESTS PASSED");
    }

    // true if the action was refused with an exception
    private static boolean denied(Runnable action) {
        try {
            action.run();
            return false;
        } catch (RuntimeException ex) {
            return true;
        }
    }

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError("Failed: " + msg);
    }
}
