package app;

import app.db.Database;
import app.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
  public static void main(String[] args) {
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception ignored) {
    }

    try {
      Database.initialize();
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
          null,
          "No se pudo inicializar la base de datos.\n\n" + e.getMessage(),
          "Error",
          JOptionPane.ERROR_MESSAGE);
      return;
    }

    SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
  }
}

