package model;

// Book blueprint (Lecture 6: Class vs Object, Encapsulation, Overloaded Constructors, 'this')
public class Book {
    private String isbn;
    private String title;
    private String author;
    private boolean available;

    // Overloaded Constructor #1: defaults available to true
    public Book(String isbn, String title, String author) {
        this(isbn, title, author, true);
    }

    // Overloaded Constructor #2: explicit availability
    public Book(String isbn, String title, String author, boolean available) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.available = available;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getStatus() {
        return available ? "Available" : "Borrowed";
    }

    public void updateDetails(String newTitle, String newAuthor) {
        if (newTitle != null && !newTitle.trim().isEmpty()) {
            this.title = newTitle.trim();
        }
        if (newAuthor != null && !newAuthor.trim().isEmpty()) {
            this.author = newAuthor.trim();
        }
    }

    @Override
    public String toString() {
        return title + " (" + isbn + ") - " + getStatus();
    }
}
