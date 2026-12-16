package model;

import data.Library;

// Child class inheriting from User (Lecture 6: Inheritance, 'super', Method Overriding, Method Overloading)
public class Admin extends User {
    private String title;

    public Admin(String userId, String name, String username, String password, String title) {
        super(userId, name, username, password); // Call parent constructor first
        this.title = title;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public String displayInfo() {
        return super.displayInfo() + " - " + title; // Call parent method using 'super'
    }

    public void addBook(Library lib, String isbn, String bookTitle, String author) {
        lib.addBook(this, isbn, bookTitle, author);
    }

    // Method Overloading #1: update book title by ISBN
    public void updateBook(Library lib, String isbn, String newTitle) {
        lib.updateBookByIsbn(this, isbn, newTitle, null);
    }

    // Method Overloading #2: update book title and/or author by ISBN
    public void updateBook(Library lib, String isbn, String newTitle, String newAuthor) {
        lib.updateBookByIsbn(this, isbn, newTitle, newAuthor);
    }

    public void removeBook(Library lib, String isbn) {
        lib.removeBookByIsbn(this, isbn);
    }

    // Figure 2: manageLibrarians()
    public Librarian addLibrarian(Library lib, String name, String password) {
        return lib.addLibrarian(this, name, password);
    }

    public void removeLibrarian(Library lib, Librarian librarian) {
        lib.removeLibrarian(this, librarian);
    }

    // Figure 2: generateReport()
    public String generateReport(Library lib) {
        return lib.generateReport();
    }

    // Figure 2: backupData()
    public String backupData(Library lib) {
        return lib.backupData(this);
    }

    // Figure 1: Set borrowing rules
    public void setBorrowingRules(Library lib, int loanDays, int maxBooks, int serviceHoursPerDay) {
        lib.updateBorrowingRules(this, loanDays, maxBooks, serviceHoursPerDay);
    }
}
