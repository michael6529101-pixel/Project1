package ui;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Book;
import service.LibraryService;

public class LibraryManagementGUI extends JFrame {
    private final JTextField txtId = new JTextField(), txtTitle = new JTextField(),
        txtAuthor = new JTextField(), txtCategory = new JTextField(), txtCopies = new JTextField();
    private final LibraryService service = new LibraryService();
    private final DefaultTableModel model;
    private final JTable table;

    public LibraryManagementGUI() {
        setTitle("Library Management System"); setSize(1150, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null);
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel heading = new JLabel("LIBRARY MANAGEMENT SYSTEM", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25)); main.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 15));
        form.setBorder(BorderFactory.createTitledBorder("Book Information"));
        addField(form, "Book ID:", txtId); addField(form, "Book Title:", txtTitle);
        addField(form, "Author:", txtAuthor); addField(form, "Category:", txtCategory);
        addField(form, "Total Copies:", txtCopies);

        String[] cols = {"Book ID", "Title", "Author", "Category", "Total Copies", "Available"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Book Records"));
        JPanel center = new JPanel(new GridLayout(1, 2, 15, 15));
        center.add(form); center.add(scroll); main.add(center, BorderLayout.CENTER);

        JButton add = new JButton("Add Book"), update = new JButton("Update"),
            delete = new JButton("Delete"), search = new JButton("Search"),
            issue = new JButton("Issue Book"), ret = new JButton("Return Book"),
            clear = new JButton("Clear");
        JPanel buttons = new JPanel(new GridLayout(2, 4, 8, 8));
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(search);
        buttons.add(issue); buttons.add(ret); buttons.add(clear); buttons.add(new JLabel(""));
        main.add(buttons, BorderLayout.SOUTH); setContentPane(main);

        add.addActionListener(e -> addBook()); update.addActionListener(e -> updateBook());
        delete.addActionListener(e -> deleteBook()); search.addActionListener(e -> searchBook());
        issue.addActionListener(e -> issueBook()); ret.addActionListener(e -> returnBook());
        clear.addActionListener(e -> clearFields());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelected();
        });
        setVisible(true);
    }
    private void addField(JPanel p, String label, JTextField field) {
        p.add(new JLabel(label)); p.add(field);
    }
    private void message(String s) { JOptionPane.showMessageDialog(this, s); }
    private boolean valid() {
        if (txtId.getText().trim().isEmpty() || txtTitle.getText().trim().isEmpty()
            || txtAuthor.getText().trim().isEmpty() || txtCategory.getText().trim().isEmpty()
            || txtCopies.getText().trim().isEmpty()) {
            message("Please fill in all book information."); return false;
        }
        try {
            if (Integer.parseInt(txtCopies.getText().trim()) < 1) {
                message("Total copies must be at least 1."); return false;
            }
        } catch (NumberFormatException ex) {
            message("Enter a valid whole number for Total Copies."); return false;
        }
        return true;
    }
    private void addBook() {
        if (!valid()) return;
        int n = Integer.parseInt(txtCopies.getText().trim());
        Book b = new Book(txtId.getText().trim(), txtTitle.getText().trim(),
            txtAuthor.getText().trim(), txtCategory.getText().trim(), n, n);
        if (service.addBook(b)) { refresh(); message("Book added successfully!"); clearFields(); }
        else message("This Book ID already exists.");
    }
    private void searchBook() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) { message("Enter a Book ID to search."); return; }
        Book b = service.searchBook(id);
        if (b == null) message("Book not found.");
        else { fill(b); message("Book found successfully!"); }
    }
    private void updateBook() {
        if (!valid()) return;
        boolean ok = service.updateBook(txtId.getText().trim(), txtTitle.getText().trim(),
            txtAuthor.getText().trim(), txtCategory.getText().trim(),
            Integer.parseInt(txtCopies.getText().trim()));
        if (ok) { refresh(); message("Book updated successfully!"); clearFields(); }
        else message("Book not found, or total copies cannot be less than issued copies.");
    }
    private void deleteBook() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) { message("Enter a Book ID."); return; }
        Book b = service.searchBook(id);
        if (b == null) { message("Book not found."); return; }
        if (b.getIssuedCopies() > 0) { message("Return issued copies before deleting this book."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this book?", "Confirm",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION && service.deleteBook(id)) {
            refresh(); message("Book deleted successfully!"); clearFields();
        }
    }
    private void issueBook() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) { message("Enter a Book ID."); return; }
        if (service.issueBook(id)) {
            refresh(); fill(service.searchBook(id)); message("Book issued successfully!");
        } else message("Book not found or no copies are available.");
    }
    private void returnBook() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) { message("Enter a Book ID."); return; }
        if (service.returnBook(id)) {
            refresh(); fill(service.searchBook(id)); message("Book returned successfully!");
        } else message("Book not found or all copies have already been returned.");
    }
    private void fill(Book b) {
        txtId.setText(b.getBookId()); txtTitle.setText(b.getTitle());
        txtAuthor.setText(b.getAuthor()); txtCategory.setText(b.getCategory());
        txtCopies.setText(String.valueOf(b.getTotalCopies()));
    }
    private void clearFields() {
        txtId.setText(""); txtTitle.setText(""); txtAuthor.setText("");
        txtCategory.setText(""); txtCopies.setText(""); table.clearSelection();
    }
    private void refresh() {
        model.setRowCount(0);
        for (Book b : service.getAllBooks()) model.addRow(new Object[] {
            b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(),
            b.getTotalCopies(), b.getAvailableCopies()
        });
    }
    private void loadSelected() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            Book b = service.searchBook(model.getValueAt(row, 0).toString());
            if (b != null) fill(b);
        }
    }
}
