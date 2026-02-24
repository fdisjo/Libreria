package app.model;

public final class Book {
  private final long id;
  private final String title;
  private final String author;
  private final Integer year;
  private final String publisher;
  private final int quantity;

  public Book(long id, String title, String author, Integer year, String publisher, int quantity) {
    this.id = id;
    this.title = title;
    this.author = author;
    this.year = year;
    this.publisher = publisher;
    this.quantity = quantity;
  }

  public long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getAuthor() {
    return author;
  }

  public Integer getYear() {
    return year;
  }

  public String getPublisher() {
    return publisher;
  }

  public int getQuantity() {
    return quantity;
  }
}

