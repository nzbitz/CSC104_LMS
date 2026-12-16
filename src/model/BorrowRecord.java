package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

// A book loan recorded by the Librarian (Figure 2: BorrowRecord)
public class BorrowRecord {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private Student student;
    private Book book;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private String returnDate;
    private String status;          // "Borrowed" or "Returned"
    private String bookCondition;   // "Good" or "Damaged"

    public BorrowRecord(Student student, Book book, LocalDate borrowDate, LocalDate dueDate) {
        this.student = student;
        this.book = book;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = "";
        this.status = "Borrowed";
        this.bookCondition = "";
    }

    public Student getStudent() { return student; }
    public Book getBook() { return book; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public String getReturnDate() { return returnDate; }
    public String getStatus() { return status; }
    public String getBookCondition() { return bookCondition; }

    public String getBorrowDateText() {
        return borrowDate.format(FMT);
    }

    public String getDueDateText() {
        return dueDate.format(FMT);
    }

    public boolean isOverdue() {
        return "Borrowed".equals(status) && LocalDate.now().isAfter(dueDate);
    }

    public int getDaysOverdue() {
        return isOverdue() ? (int) ChronoUnit.DAYS.between(dueDate, LocalDate.now()) : 0;
    }

    // "On time" or "Overdue" (used by the status pills)
    public String getLoanStatus() {
        return isOverdue() ? "Overdue" : "On time";
    }

    public void markReturned(String condition) {
        this.status = "Returned";
        this.bookCondition = condition;
        this.returnDate = LocalDate.now().format(FMT);
    }
}
