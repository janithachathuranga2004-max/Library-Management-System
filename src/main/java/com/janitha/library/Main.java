package com.janitha.library;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class Main extends JFrame {
    private final JTabbedPane tabs = new JTabbedPane();

    public Main() {
        setTitle("Library Management System");
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabs.addTab("Books", createBooksPanel());
        tabs.addTab("Members", createMembersPanel());
        tabs.addTab("Issue / Return", createBorrowPanel());
        add(tabs);

        try (Connection ignored = DBConnection.getConnection()) {
            setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot connect to MySQL. Check DBConnection.java and import database/library_management.sql.\n\n" + ex.getMessage(),
                    "Database Connection Error", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }

    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(2, 5, 6, 6));
        JTextField title = new JTextField();
        JTextField author = new JTextField();
        JTextField category = new JTextField();
        JTextField quantity = new JTextField();
        JTextField search = new JTextField();

        form.add(new JLabel("Book title"));
        form.add(new JLabel("Author"));
        form.add(new JLabel("Category"));
        form.add(new JLabel("Quantity"));
        form.add(new JLabel("Search title"));
        form.add(title); form.add(author); form.add(category); form.add(quantity); form.add(search);

        String[] columns = {"ID", "Title", "Author", "Category", "Quantity"};
        JTable table = new JTable();
        Runnable refresh = () -> loadBooks(table, search.getText().trim());

        JButton add = new JButton("Add Book");
        JButton update = new JButton("Update Selected");
        JButton delete = new JButton("Delete Selected");
        JButton clear = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(clear);

        add.addActionListener(e -> {
            try {
                String t = title.getText().trim(), a = author.getText().trim();
                int q = Integer.parseInt(quantity.getText().trim());
                if (t.isEmpty() || a.isEmpty() || q < 0) throw new IllegalArgumentException();
                try (Connection c = DBConnection.getConnection();
                     PreparedStatement p = c.prepareStatement(
                             "INSERT INTO books(title,author,category,quantity) VALUES(?,?,?,?)")) {
                    p.setString(1, t); p.setString(2, a); p.setString(3, category.getText().trim()); p.setInt(4, q);
                    p.executeUpdate();
                }
                clearFields(title, author, category, quantity); refresh.run();
            } catch (Exception ex) { showError("Enter a title, author and valid quantity (0 or more).", ex); }
        });

        update.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { message("Select a book first."); return; }
            try {
                int id = (int) table.getValueAt(row, 0);
                String t = title.getText().trim(), a = author.getText().trim();
                int q = Integer.parseInt(quantity.getText().trim());
                if (t.isEmpty() || a.isEmpty() || q < 0) throw new IllegalArgumentException();
                try (Connection c = DBConnection.getConnection();
                     PreparedStatement p = c.prepareStatement(
                             "UPDATE books SET title=?,author=?,category=?,quantity=? WHERE book_id=?")) {
                    p.setString(1,t); p.setString(2,a); p.setString(3,category.getText().trim()); p.setInt(4,q); p.setInt(5,id);
                    p.executeUpdate();
                }
                refresh.run();
            } catch (Exception ex) { showError("Select a row and enter valid book details.", ex); }
        });

        delete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { message("Select a book first."); return; }
            int id = (int) table.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Delete selected book?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try (Connection c = DBConnection.getConnection();
                 PreparedStatement p = c.prepareStatement("DELETE FROM books WHERE book_id=?")) {
                p.setInt(1, id); p.executeUpdate(); refresh.run();
            } catch (SQLException ex) { showError("This book may have borrowing records, so it cannot be deleted.", ex); }
        });

        clear.addActionListener(e -> clearFields(title, author, category, quantity));
        search.addActionListener(e -> refresh.run());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                title.setText(String.valueOf(table.getValueAt(r,1)));
                author.setText(String.valueOf(table.getValueAt(r,2)));
                category.setText(String.valueOf(table.getValueAt(r,3)));
                quantity.setText(String.valueOf(table.getValueAt(r,4)));
            }
        });

        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        refresh.run();
        return panel;
    }

    private JPanel createMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        JPanel form = new JPanel(new GridLayout(2,3,6,6));
        JTextField name = new JTextField(), phone = new JTextField(), email = new JTextField();
        form.add(new JLabel("Full name")); form.add(new JLabel("Phone")); form.add(new JLabel("Email"));
        form.add(name); form.add(phone); form.add(email);
        JTable table = new JTable();
        JButton add = new JButton("Add Member"), refresh = new JButton("Refresh");
        JPanel buttons = new JPanel(); buttons.add(add); buttons.add(refresh);
        Runnable load = () -> loadMembers(table);
        add.addActionListener(e -> {
            if (name.getText().trim().isEmpty()) { message("Enter member name."); return; }
            try (Connection c = DBConnection.getConnection();
                 PreparedStatement p = c.prepareStatement("INSERT INTO members(full_name,phone,email) VALUES(?,?,?)")) {
                p.setString(1,name.getText().trim()); p.setString(2,phone.getText().trim()); p.setString(3,email.getText().trim());
                p.executeUpdate(); clearFields(name,phone,email); load.run();
            } catch (SQLException ex) { showError("Could not add member.", ex); }
        });
        refresh.addActionListener(e -> load.run());
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        panel.add(form,BorderLayout.NORTH); panel.add(new JScrollPane(table),BorderLayout.CENTER); panel.add(buttons,BorderLayout.SOUTH);
        load.run();
        return panel;
    }

    private JPanel createBorrowPanel() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        JPanel form = new JPanel(new GridLayout(2,4,6,6));
        JTextField bookId = new JTextField(), memberId = new JTextField();
        form.add(new JLabel("Book ID")); form.add(new JLabel("Member ID")); form.add(new JLabel("")); form.add(new JLabel(""));
        form.add(bookId); form.add(memberId);
        JTable table = new JTable();
        JButton issue = new JButton("Issue Book"), returnBook = new JButton("Return Selected"), refresh = new JButton("Refresh");
        JPanel buttons = new JPanel(); buttons.add(issue); buttons.add(returnBook); buttons.add(refresh);
        Runnable load = () -> loadBorrowRecords(table);

        issue.addActionListener(e -> {
            try {
                int bid = Integer.parseInt(bookId.getText().trim());
                int mid = Integer.parseInt(memberId.getText().trim());
                try (Connection c = DBConnection.getConnection()) {
                    c.setAutoCommit(false);
                    try {
                        int available;
                        try (PreparedStatement p = c.prepareStatement("SELECT quantity FROM books WHERE book_id=? FOR UPDATE")) {
                            p.setInt(1,bid);
                            try (ResultSet r = p.executeQuery()) {
                                if (!r.next()) throw new SQLException("Book ID not found.");
                                available = r.getInt(1);
                            }
                        }
                        try (PreparedStatement p = c.prepareStatement("SELECT member_id FROM members WHERE member_id=?")) {
                            p.setInt(1,mid);
                            try (ResultSet r = p.executeQuery()) { if (!r.next()) throw new SQLException("Member ID not found."); }
                        }
                        if (available <= 0) throw new SQLException("No available copies of this book.");
                        try (PreparedStatement p = c.prepareStatement("UPDATE books SET quantity=quantity-1 WHERE book_id=?")) {
                            p.setInt(1,bid); p.executeUpdate();
                        }
                        try (PreparedStatement p = c.prepareStatement(
                                "INSERT INTO borrow_records(book_id,member_id,issue_date,status) VALUES(?,?,?,'ISSUED')")) {
                            p.setInt(1,bid); p.setInt(2,mid); p.setDate(3,Date.valueOf(LocalDate.now())); p.executeUpdate();
                        }
                        c.commit();
                    } catch (Exception ex) { c.rollback(); throw ex; }
                    finally { c.setAutoCommit(true); }
                }
                bookId.setText(""); memberId.setText(""); load.run(); loadBooksFromBorrowRefresh();
            } catch (Exception ex) { showError("Check Book ID and Member ID. " + ex.getMessage(), ex); }
        });

        returnBook.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { message("Select an issued record first."); return; }
            int recordId = (int)table.getValueAt(row,0);
            try (Connection c = DBConnection.getConnection()) {
                c.setAutoCommit(false);
                try {
                    int bid;
                    try (PreparedStatement p = c.prepareStatement("SELECT book_id FROM borrow_records WHERE record_id=? AND status='ISSUED' FOR UPDATE")) {
                        p.setInt(1,recordId);
                        try (ResultSet r = p.executeQuery()) {
                            if (!r.next()) throw new SQLException("This record is already returned.");
                            bid = r.getInt(1);
                        }
                    }
                    try (PreparedStatement p = c.prepareStatement("UPDATE borrow_records SET status='RETURNED', return_date=? WHERE record_id=?")) {
                        p.setDate(1,Date.valueOf(LocalDate.now())); p.setInt(2,recordId); p.executeUpdate();
                    }
                    try (PreparedStatement p = c.prepareStatement("UPDATE books SET quantity=quantity+1 WHERE book_id=?")) {
                        p.setInt(1,bid); p.executeUpdate();
                    }
                    c.commit();
                } catch (Exception ex) { c.rollback(); throw ex; }
                finally { c.setAutoCommit(true); }
                load.run(); loadBooksFromBorrowRefresh();
            } catch (Exception ex) { showError("Could not return book.", ex); }
        });
        refresh.addActionListener(e -> load.run());
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        panel.add(form,BorderLayout.NORTH); panel.add(new JScrollPane(table),BorderLayout.CENTER); panel.add(buttons,BorderLayout.SOUTH);
        load.run();
        return panel;
    }

    private void loadBooksFromBorrowRefresh() {
        // Book quantities are refreshed when the Books tab is opened or its search is used.
    }

    private void loadBooks(JTable table, String search) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "SELECT book_id,title,author,COALESCE(category,''),quantity FROM books WHERE title LIKE ? ORDER BY book_id")) {
            p.setString(1, "%" + search + "%");
            try (ResultSet r = p.executeQuery()) { table.setModel(DbUtils.from(r)); }
        } catch (SQLException ex) { showError("Could not load books.", ex); }
    }

    private void loadMembers(JTable table) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT member_id,full_name,phone,email FROM members ORDER BY member_id");
             ResultSet r = p.executeQuery()) { table.setModel(DbUtils.from(r)); }
        catch (SQLException ex) { showError("Could not load members.", ex); }
    }

    private void loadBorrowRecords(JTable table) {
        String sql = "SELECT br.record_id,b.title,m.full_name,br.issue_date,br.return_date,br.status " +
                "FROM borrow_records br JOIN books b ON br.book_id=b.book_id " +
                "JOIN members m ON br.member_id=m.member_id ORDER BY br.record_id DESC";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) { table.setModel(DbUtils.from(r)); }
        catch (SQLException ex) { showError("Could not load borrowing records.", ex); }
    }

    private void clearFields(JTextField... fields) { for (JTextField f : fields) f.setText(""); }
    private void message(String text) { JOptionPane.showMessageDialog(this, text); }
    private void showError(String message, Exception ex) {
        JOptionPane.showMessageDialog(this, message + "\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
