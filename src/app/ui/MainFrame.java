package app.ui;

import app.dao.BookDao;
import app.model.Book;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public final class MainFrame extends JFrame {
  private final BookDao bookDao = new BookDao();

  private final JTextField titleField = new JTextField(40);
  private final JTextField authorField = new JTextField(40);
  private final JTextField yearField = new JTextField(40);
  private final JTextField publisherField = new JTextField(40);
  private final JTextField quantityField = new JTextField(40);

  private final DefaultTableModel tableModel =
      new DefaultTableModel(new Object[] {"ID", "Título", "Autor", "Año", "Editorial", "Cantidad"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
          return false;
        }
      };

  private final JTable table = new JTable(tableModel);
  private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);

  private Long selectedId = null;

  public MainFrame() {
    super("CRUD Librería");
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setMinimumSize(new Dimension(900, 600));
    setLocationRelativeTo(null);

    JPanel root = new JPanel(new BorderLayout(12, 12));
    root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    setContentPane(root);

    root.add(buildFormPanel(), BorderLayout.NORTH);
    root.add(buildTablePanel(), BorderLayout.CENTER);
    root.add(statusLabel, BorderLayout.SOUTH);

    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getSelectionModel()
        .addListSelectionListener(
            e -> {
              if (e.getValueIsAdjusting()) return;
              int row = table.getSelectedRow();
              if (row < 0) {
                selectedId = null;
                return;
              }

              selectedId = ((Number) tableModel.getValueAt(row, 0)).longValue();
              titleField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
              authorField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
              yearField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
              publisherField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
              quantityField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
            });

    refreshTable();
  }

  private JPanel buildFormPanel() {
    JPanel container = new JPanel(new BorderLayout(8, 8));

    JLabel header = new JLabel("Registro de Libros");
    header.setFont(header.getFont().deriveFont(header.getFont().getStyle() | java.awt.Font.BOLD, 18f));
    container.add(header, BorderLayout.NORTH);

    JPanel form = new JPanel(new GridBagLayout());
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(6, 6, 6, 6);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.weightx = 0;

    addRow(form, c, 0, "Título:", titleField);
    addRow(form, c, 1, "Autor:", authorField);
    addRow(form, c, 2, "Año:", yearField);
    addRow(form, c, 3, "Editorial:", publisherField);
    addRow(form, c, 4, "Cantidad:", quantityField);

    container.add(form, BorderLayout.CENTER);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    JButton addButton = new JButton("Agregar");
    JButton updateButton = new JButton("Actualizar");
    JButton deleteButton = new JButton("Eliminar");
    JButton clearButton = new JButton("Limpiar");

    addButton.addActionListener(e -> onAdd());
    updateButton.addActionListener(e -> onUpdate());
    deleteButton.addActionListener(e -> onDelete());
    clearButton.addActionListener(e -> clearFormAndSelection());

    buttons.add(addButton);
    buttons.add(updateButton);
    buttons.add(deleteButton);
    buttons.add(clearButton);
    container.add(buttons, BorderLayout.SOUTH);

    return container;
  }

  private JPanel buildTablePanel() {
    JPanel panel = new JPanel(new BorderLayout());
    JScrollPane scroll = new JScrollPane(table);
    table.setFillsViewportHeight(true);
    panel.add(scroll, BorderLayout.CENTER);
    return panel;
  }

  private static void addRow(
      JPanel panel, GridBagConstraints c, int row, String labelText, JTextField field) {
    c.gridy = row;

    c.gridx = 0;
    c.weightx = 0;
    panel.add(new JLabel(labelText), c);

    c.gridx = 1;
    c.weightx = 1;
    panel.add(field, c);
  }

  private void onAdd() {
    Book book;
    try {
      book = readBookFromForm(-1);
    } catch (IllegalArgumentException e) {
      showError(e.getMessage());
      return;
    }

    try {
      bookDao.insert(book);
      clearFormAndSelection();
      refreshTable();
      setStatus("Libro agregado.");
    } catch (Exception e) {
      showError("No se pudo agregar.\n\n" + e.getMessage());
    }
  }

  private void onUpdate() {
    if (selectedId == null) {
      showError("Selecciona un libro en la tabla para actualizar.");
      return;
    }

    Book book;
    try {
      book = readBookFromForm(selectedId);
    } catch (IllegalArgumentException e) {
      showError(e.getMessage());
      return;
    }

    try {
      boolean ok = bookDao.update(book);
      if (!ok) {
        showError("No se encontró el libro para actualizar (ID: " + selectedId + ").");
        return;
      }
      clearFormAndSelection();
      refreshTable();
      setStatus("Libro actualizado.");
    } catch (Exception e) {
      showError("No se pudo actualizar.\n\n" + e.getMessage());
    }
  }

  private void onDelete() {
    if (selectedId == null) {
      showError("Selecciona un libro en la tabla para eliminar.");
      return;
    }

    int confirm =
        JOptionPane.showConfirmDialog(
            this,
            "¿Eliminar el libro seleccionado (ID: " + selectedId + ")?",
            "Confirmar",
            JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;

    try {
      boolean ok = bookDao.delete(selectedId);
      if (!ok) {
        showError("No se encontró el libro para eliminar (ID: " + selectedId + ").");
        return;
      }
      clearFormAndSelection();
      refreshTable();
      setStatus("Libro eliminado.");
    } catch (Exception e) {
      showError("No se pudo eliminar.\n\n" + e.getMessage());
    }
  }

  private Book readBookFromForm(long id) {
    String title = titleField.getText() == null ? "" : titleField.getText().trim();
    if (title.isEmpty()) throw new IllegalArgumentException("El título es obligatorio.");

    String author = authorField.getText() == null ? "" : authorField.getText().trim();
    String publisher = publisherField.getText() == null ? "" : publisherField.getText().trim();

    Integer year = null;
    String yearText = yearField.getText() == null ? "" : yearField.getText().trim();
    if (!yearText.isEmpty()) {
      try {
        year = Integer.parseInt(yearText);
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("El año debe ser un número entero.");
      }
    }

    int quantity;
    String quantityText = quantityField.getText() == null ? "" : quantityField.getText().trim();
    if (quantityText.isEmpty()) throw new IllegalArgumentException("La cantidad es obligatoria.");
    try {
      quantity = Integer.parseInt(quantityText);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("La cantidad debe ser un número entero.");
    }
    if (quantity < 0) throw new IllegalArgumentException("La cantidad no puede ser negativa.");

    return new Book(id, title, author, year, publisher, quantity);
  }

  private void refreshTable() {
    SwingUtilities.invokeLater(
        () -> {
          try {
            List<Book> books = bookDao.findAll();
            tableModel.setRowCount(0);
            for (Book book : books) {
              tableModel.addRow(
                  new Object[] {
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor() == null ? "" : book.getAuthor(),
                    book.getYear() == null ? "" : book.getYear(),
                    book.getPublisher() == null ? "" : book.getPublisher(),
                    book.getQuantity()
                  });
            }
            if (books.isEmpty()) {
              setStatus("Tabla sin contenido");
            } else {
              setStatus(" ");
            }
          } catch (Exception e) {
            showError("No se pudo cargar la lista.\n\n" + e.getMessage());
          }
        });
  }

  private void clearFormAndSelection() {
    selectedId = null;
    table.clearSelection();
    titleField.setText("");
    authorField.setText("");
    yearField.setText("");
    publisherField.setText("");
    quantityField.setText("");
    setStatus(" ");
  }

  private void setStatus(String message) {
    statusLabel.setText(message == null ? " " : message);
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Atención", JOptionPane.WARNING_MESSAGE);
  }
}

