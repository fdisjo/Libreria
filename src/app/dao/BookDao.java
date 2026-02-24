package app.dao;

import app.db.Database;
import app.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class BookDao {
  public long insert(Book book) throws Exception {
    String sql =
        "INSERT INTO libros (titulo, autor, anio, editorial, cantidad) VALUES (?, ?, ?, ?, ?)";

    try (Connection connection = Database.getConnection();
        PreparedStatement statement =
            connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      statement.setString(1, book.getTitle());
      statement.setString(2, emptyToNull(book.getAuthor()));
      if (book.getYear() == null) {
        statement.setObject(3, null);
      } else {
        statement.setInt(3, book.getYear());
      }
      statement.setString(4, emptyToNull(book.getPublisher()));
      statement.setInt(5, book.getQuantity());
      statement.executeUpdate();

      try (ResultSet keys = statement.getGeneratedKeys()) {
        if (keys.next()) {
          return keys.getLong(1);
        }
      }
    }
    return -1;
  }

  public boolean update(Book book) throws Exception {
    String sql =
        "UPDATE libros SET titulo = ?, autor = ?, anio = ?, editorial = ?, cantidad = ? WHERE id = ?";

    try (Connection connection = Database.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, book.getTitle());
      statement.setString(2, emptyToNull(book.getAuthor()));
      if (book.getYear() == null) {
        statement.setObject(3, null);
      } else {
        statement.setInt(3, book.getYear());
      }
      statement.setString(4, emptyToNull(book.getPublisher()));
      statement.setInt(5, book.getQuantity());
      statement.setLong(6, book.getId());
      return statement.executeUpdate() == 1;
    }
  }

  public boolean delete(long id) throws Exception {
    String sql = "DELETE FROM libros WHERE id = ?";
    try (Connection connection = Database.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setLong(1, id);
      return statement.executeUpdate() == 1;
    }
  }

  public List<Book> findAll() throws Exception {
    String sql =
        "SELECT id, titulo, autor, anio, editorial, cantidad FROM libros ORDER BY id DESC";

    List<Book> result = new ArrayList<>();
    try (Connection connection = Database.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        long id = rs.getLong("id");
        String title = rs.getString("titulo");
        String author = rs.getString("autor");
        Integer year = null;
        Object yearObj = rs.getObject("anio");
        if (yearObj instanceof Number number) {
          year = number.intValue();
        }
        String publisher = rs.getString("editorial");
        int quantity = rs.getInt("cantidad");
        result.add(new Book(id, title, author, year, publisher, quantity));
      }
    }
    return result;
  }

  private static String emptyToNull(String value) {
    if (value == null) return null;
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
