package app.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
  private static final Path DATA_DIR = Path.of("data");
  private static final Path DB_FILE = DATA_DIR.resolve("biblioteca.db");
  private static final String JDBC_URL =
      "jdbc:sqlite:" + DB_FILE.toAbsolutePath().toString().replace('\\', '/');

  private Database() {}

  public static void initialize() {
    try {
      Class.forName("org.sqlite.JDBC");
    } catch (ClassNotFoundException e) {
      throw new IllegalStateException("No se encontró el driver SQLite (sqlite-jdbc).", e);
    }

    try {
      Files.createDirectories(DATA_DIR);
    } catch (Exception e) {
      throw new IllegalStateException("No se pudo crear el directorio de datos: " + DATA_DIR, e);
    }

    String ddl =
        """
        CREATE TABLE IF NOT EXISTS libros (
          id INTEGER PRIMARY KEY AUTOINCREMENT,
          titulo TEXT NOT NULL,
          autor TEXT,
          anio INTEGER,
          editorial TEXT,
          cantidad INTEGER NOT NULL DEFAULT 0
        );
        """;

    try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
      statement.executeUpdate(ddl);
    } catch (SQLException e) {
      throw new IllegalStateException("No se pudo crear/verificar el esquema en " + DB_FILE, e);
    }
  }

  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(JDBC_URL);
  }
}
