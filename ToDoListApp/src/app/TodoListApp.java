package app;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class TodoListApp extends JFrame {
    private JTable tableTasks;
    private JTextField txtTitle, txtDueDate, txtDeadline;
    private JTextArea txtDescription;
    private JButton btnAdd, btnUpdate, btnDelete;
    private DefaultTableModel model;
    private SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy");
    private SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd");

    public TodoListApp() {
        setTitle("📝 To-Do List App");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblHeader = new JLabel("DAFTAR TUGAS", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblHeader.setBounds(250, 10, 300, 30);
        add(lblHeader);

        JLabel lblTitle = new JLabel("Judul Tugas:");
        lblTitle.setBounds(50, 60, 120, 25);
        add(lblTitle);

        txtTitle = new JTextField();
        txtTitle.setBounds(180, 60, 200, 25);
        add(txtTitle);

        JLabel lblDesc = new JLabel("Deskripsi:");
        lblDesc.setBounds(50, 95, 120, 25);
        add(lblDesc);

        txtDescription = new JTextArea();
        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setBounds(180, 95, 200, 60);
        add(scrollDesc);

        JLabel lblDate = new JLabel("Tanggal:");
        lblDate.setBounds(50, 165, 120, 25);
        add(lblDate);

        txtDueDate = new JTextField("dd/MM/yyyy");
        txtDueDate.setBounds(180, 165, 200, 25);
        add(txtDueDate);

        JLabel lblDeadline = new JLabel("Deadline:");
        lblDeadline.setBounds(50, 200, 120, 25);
        add(lblDeadline);

        txtDeadline = new JTextField("dd/MM/yyyy");
        txtDeadline.setBounds(180, 200, 200, 25);
        add(txtDeadline);

        btnAdd = new JButton("Tambah");
        btnAdd.setBounds(420, 80, 100, 30);
        add(btnAdd);

        btnUpdate = new JButton("Ubah");
        btnUpdate.setBounds(530, 80, 100, 30);
        add(btnUpdate);

        btnDelete = new JButton("Hapus");
        btnDelete.setBounds(640, 80, 100, 30);
        add(btnDelete);

        model = new DefaultTableModel(new String[]{"ID", "Judul", "Deskripsi", "Tanggal", "Deadline", "Status"}, 0);
        tableTasks = new JTable(model);
        JScrollPane scrollTable = new JScrollPane(tableTasks);
        scrollTable.setBounds(50, 260, 700, 270);
        add(scrollTable);

        getContentPane().setBackground(new Color(245, 245, 250));
        btnAdd.setBackground(new Color(0, 153, 76));
        btnAdd.setForeground(Color.WHITE);
        btnUpdate.setBackground(new Color(255, 204, 0));
        btnDelete.setBackground(new Color(204, 0, 0));
        btnDelete.setForeground(Color.WHITE);

        btnAdd.addActionListener(e -> addTask());
        btnUpdate.addActionListener(e -> updateTask());
        btnDelete.addActionListener(e -> deleteTask());

        loadTasks();
    }

    private void loadTasks() {
        model.setRowCount(0);
        try (Connection c = DBConnection.getConnection()) {
            PreparedStatement ps = c.prepareStatement("SELECT * FROM tasks");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String dueDate = formatDateForDisplay(rs.getString("due_date"));
                String deadline = formatDateForDisplay(rs.getString("deadline"));
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        dueDate,
                        deadline,
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage());
        }
    }

    private void addTask() {
        try (Connection c = DBConnection.getConnection()) {
            String sql = "INSERT INTO tasks (title, description, due_date, deadline, status) VALUES (?, ?, ?, ?, 'Belum Selesai')";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, txtTitle.getText());
            ps.setString(2, txtDescription.getText());
            ps.setString(3, formatDateForDB(txtDueDate.getText()));
            ps.setString(4, formatDateForDB(txtDeadline.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Tugas berhasil ditambahkan!");
            loadTasks();
        } catch (SQLException | ParseException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateTask() {
        int row = tableTasks.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin diubah!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        try (Connection c = DBConnection.getConnection()) {
            String sql = "UPDATE tasks SET title=?, description=?, due_date=?, deadline=? WHERE id=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, txtTitle.getText());
            ps.setString(2, txtDescription.getText());
            ps.setString(3, formatDateForDB(txtDueDate.getText()));
            ps.setString(4, formatDateForDB(txtDeadline.getText()));
            ps.setInt(5, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Tugas berhasil diubah!");
            loadTasks();
        } catch (SQLException | ParseException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteTask() {
        int row = tableTasks.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        try (Connection c = DBConnection.getConnection()) {
            PreparedStatement ps = c.prepareStatement("DELETE FROM tasks WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Tugas berhasil dihapus!");
            loadTasks();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private String formatDateForDB(String date) throws ParseException {
        java.util.Date parsed = inputFormat.parse(date);
        return dbFormat.format(parsed);
    }

    private String formatDateForDisplay(String date) {
        try {
            java.util.Date parsed = dbFormat.parse(date);
            return inputFormat.format(parsed);
        } catch (Exception e) {
            return date;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            System.out.println("Gagal ubah tampilan.");
        }
        SwingUtilities.invokeLater(() -> new TodoListApp().setVisible(true));
    }
}
