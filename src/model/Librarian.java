package model;

import data.Library;
import java.time.LocalDate;
import java.util.ArrayList;

// Child class inheriting from User (Figure 2: Librarian)
// The Librarian records every desk transaction for the students.
public class Librarian extends User {
    private String employeeId;

    public Librarian(String userId, String name, String username, String password, String employeeId) {
        super(userId, name, username, password); // Call parent constructor first
        this.employeeId = employeeId;
    }

    public String getEmployeeId() { return employeeId; }

    @Override
    public String getRole() {
        return "Librarian";
    }

    @Override
    public String displayInfo() {
        return super.displayInfo() + " | Employee " + employeeId;
    }

    public Student registerStudent(Library lib, String name, String studentId, String course, String yearLevel) {
        return lib.registerStudent(this, name, studentId, course, yearLevel);
    }

    public ArrayList<Book> searchBook(Library lib, String title) {
        return lib.searchByTitle(title);
    }

    // Method Overloading #1: issue a book borrowed today
    public BorrowRecord issueBook(Library lib, Student student, Book book) {
        return lib.borrowBook(this, student, book);
    }

    // Method Overloading #2: issue a book with the date the student borrowed it
    public BorrowRecord issueBook(Library lib, Student student, Book book, LocalDate borrowDate) {
        return lib.borrowBook(this, student, book, borrowDate);
    }


    // Method Overloading #1: return a book in good condition
    public void processReturn(Library lib, Book book) {
        lib.processReturn(book, this, "Good", "", 0);
    }

    // Method Overloading #2: return a damaged book and collect a fee
    public void processReturn(Library lib, Book book, String damageNotes, double fee) {
        lib.processReturn(book, this, "Damaged", damageNotes, fee);
    }

    public int trackOverdue(Library lib) {
        return lib.trackOverdue();
    }

    public void logServiceHours(Library lib, ClearanceHold hold, int hours) {
        lib.logServiceHours(this, hold, hours);
    }
}
