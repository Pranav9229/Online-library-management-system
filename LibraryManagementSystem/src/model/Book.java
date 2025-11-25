package model;

public class Book extends Person implements Comparable<Book> {
    private String isbn;
    private String title;
    private String author;
    private String genre;
    private int publicationYear;
    private int totalCopies;
    private int availableCopies;
    private double price;

    public Book(int id, String isbn, String title, String author, String genre,
                int publicationYear, int totalCopies, double price) {
        super(id, title, "", ""); // Using title as name for Person class
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.publicationYear = publicationYear;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.price = price;
    }

    // Getters and setters
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getPublicationYear() { return publicationYear; }
    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void borrowBook() {
        if (isAvailable()) {
            availableCopies--;
        }
    }

    public void returnBook() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
    }

    @Override
    public String getDisplayInfo() {
        return String.format("Book: %s by %s (%s) - Available: %d/%d",
                title, author, publicationYear, availableCopies, totalCopies);
    }

    @Override
    public int compareTo(Book other) {
        return this.title.compareTo(other.title);
    }

    @Override
    public String toString() {
        return String.format("Book[ID: %d, ISBN: %s, Title: %s, Author: %s, Genre: %s, " +
                        "Year: %d, Available: %d/%d, Price: $%.2f]",
                id, isbn, title, author, genre, publicationYear,
                availableCopies, totalCopies, price);
    }
}