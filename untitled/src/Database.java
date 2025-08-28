import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Model Classes
class Item {
    int id;
    String name;
    String category;
    String location;
    String status;
    int quantity;

    public Item(int id, String name, String category, String location, String status, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.location = location;
        this.status = status;
        this.quantity = quantity;
    }
}

// Database Handler Class (JDBC)
class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/CommunityDonationDB";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "your_password";  // replace with your MySQL root password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void addItem(Item item) {
        String sql = "INSERT INTO items (name, category, location, quantity, status) VALUES (?, ?, ?, ?, 'available')";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.name);
            pstmt.setString(2, item.category);
            pstmt.setString(3, item.location);
            pstmt.setInt(4, item.quantity);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Item> getAvailableItems(String filterLocation, String filterCategory) {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM items WHERE status='available'";
        if (!filterLocation.isEmpty() || !filterCategory.isEmpty()) {
            sql += " AND ";
            List<String> conditions = new ArrayList<>();
            if (!filterLocation.isEmpty()) conditions.add("location='" + filterLocation + "'");
            if (!filterCategory.isEmpty()) conditions.add("category='" + filterCategory + "'");
            sql += String.join(" AND ", conditions);
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                items.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getString("status"),
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public static void updateItem(Item item) {
        String sql = "UPDATE items SET name=?, category=?, location=?, quantity=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.name);
            pstmt.setString(2, item.category);
            pstmt.setString(3, item.location);
            pstmt.setInt(4, item.quantity);
            pstmt.setInt(5, item.id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteItem(int itemId) {
        String sql = "DELETE FROM items WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, itemId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Item> searchItemsByName(String keyword) {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM items WHERE status='available' AND LOWER(name) LIKE ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                items.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getString("status"),
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
}

// GUI Class
public class CommunityDonationTracker {
    private JFrame frame;
    private JTable table;
    private JTextField nameField, categoryField, locationField, quantityField, searchField;
    private JComboBox<String> locationFilterBox, categoryFilterBox;
    private JButton editButton, deleteButton;
    private int selectedItemId = -1;

    public CommunityDonationTracker() {
        frame = new JFrame("Community Donation Tracker");
        frame.setSize(1000, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        Font font = new Font("Arial", Font.PLAIN, 14);
        Color bgColor = new Color(240, 248, 255);
        Color panelColor = new Color(224, 255, 255);
        Color buttonColor = new Color(100, 149, 237);
        Color buttonText = Color.WHITE;

        JPanel topPanel = new JPanel(new GridLayout(3, 1));
        topPanel.setBackground(bgColor);

        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.setBackground(panelColor);
        nameField = new JTextField(10);
        categoryField = new JTextField(10);
        locationField = new JTextField(10);
        quantityField = new JTextField(5);
        JButton addButton = new JButton("Add Donation");
        editButton = new JButton("Edit Item");
        deleteButton = new JButton("Delete Item");

        styleButton(addButton, buttonColor, buttonText, font);
        styleButton(editButton, buttonColor, buttonText, font);
        styleButton(deleteButton, buttonColor, buttonText, font);

        inputPanel.add(new JLabel("Item Name:")).setFont(font);
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Category:")).setFont(font);
        inputPanel.add(categoryField);
        inputPanel.add(new JLabel("Location:")).setFont(font);
        inputPanel.add(locationField);
        inputPanel.add(new JLabel("Quantity:")).setFont(font);
        inputPanel.add(quantityField);
        inputPanel.add(addButton);
        inputPanel.add(editButton);
        inputPanel.add(deleteButton);

        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.setBackground(panelColor);
        locationFilterBox = new JComboBox<>(new String[]{"", "Delhi", "Mumbai", "Kolkata", "Chennai"});
        categoryFilterBox = new JComboBox<>(new String[]{"", "Clothes", "Books", "Stationery"});
        JButton filterButton = new JButton("Filter Items");
        styleButton(filterButton, buttonColor, buttonText, font);

        filterPanel.add(new JLabel("Filter by Location:")).setFont(font);
        filterPanel.add(locationFilterBox);
        filterPanel.add(new JLabel("Category:")).setFont(font);
        filterPanel.add(categoryFilterBox);
        filterPanel.add(filterButton);

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.setBackground(panelColor);
        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        styleButton(searchButton, buttonColor, buttonText, font);

        searchPanel.add(new JLabel("Search by Name:")).setFont(font);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        topPanel.add(inputPanel);
        topPanel.add(filterPanel);
        topPanel.add(searchPanel);
        frame.add(topPanel, BorderLayout.NORTH);

        table = new JTable();
        table.setFont(font);
        table.setRowHeight(25);
        table.setBackground(new Color(250, 250, 250));
        table.setGridColor(Color.LIGHT_GRAY);
        table.setFillsViewportHeight(true);
        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                selectedItemId = Integer.parseInt(table.getValueAt(table.getSelectedRow(), 0).toString());
                nameField.setText(table.getValueAt(table.getSelectedRow(), 1).toString());
                categoryField.setText(table.getValueAt(table.getSelectedRow(), 2).toString());
                locationField.setText(table.getValueAt(table.getSelectedRow(), 3).toString());
                quantityField.setText(table.getValueAt(table.getSelectedRow(), 4).toString());
            }
        });

        addButton.addActionListener(e -> {
            String name = nameField.getText();
            String category = categoryField.getText();
            String location = locationField.getText();
            String quantityText = quantityField.getText();
            if (!name.isEmpty() && !category.isEmpty() && !location.isEmpty() && !quantityText.isEmpty()) {
                try {
                    int quantity = Integer.parseInt(quantityText);
                    Item newItem = new Item(0, name, category, location, "available", quantity);
                    Database.addItem(newItem);
                    JOptionPane.showMessageDialog(frame, "Item added for donation.");
                    clearInputFields();
                    refreshTable("", "");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Quantity must be a number.");
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Please fill all fields.");
            }
        });

        editButton.addActionListener(e -> {
            if (selectedItemId != -1) {
                try {
                    int quantity = Integer.parseInt(quantityField.getText());
                    Item updatedItem = new Item(selectedItemId, nameField.getText(), categoryField.getText(), locationField.getText(), "available", quantity);
                    Database.updateItem(updatedItem);
                    JOptionPane.showMessageDialog(frame, "Item updated.");
                    clearInputFields();
                    refreshTable("", "");
                    selectedItemId = -1;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Invalid quantity.");
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Select an item to edit.");
            }
        });

        deleteButton.addActionListener(e -> {
            if (selectedItemId != -1) {
                Database.deleteItem(selectedItemId);
                JOptionPane.showMessageDialog(frame, "Item deleted.");
                clearInputFields();
                refreshTable("", "");
                selectedItemId = -1;
            } else {
                JOptionPane.showMessageDialog(frame, "Select an item to delete.");
            }
        });

        filterButton.addActionListener(e -> {
            refreshTable((String) locationFilterBox.getSelectedItem(), (String) categoryFilterBox.getSelectedItem());
        });

        searchButton.addActionListener(e -> {
            List<Item> items = Database.searchItemsByName(searchField.getText().trim());
            updateTable(items);
        });

        refreshTable("", "");
        frame.setVisible(true);
    }

    private void refreshTable(String location, String category) {
        List<Item> items = Database.getAvailableItems(location, category);
        updateTable(items);
    }

    private void updateTable(List<Item> items) {
        String[] columns = {"ID", "Name", "Category", "Location", "Quantity", "Status"};
        String[][] data = new String[items.size()][6];
        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            data[i][0] = String.valueOf(it.id);
            data[i][1] = it.name;
            data[i][2] = it.category;
            data[i][3] = it.location;
            data[i][4] = String.valueOf(it.quantity);
            data[i][5] = it.status;
        }
        table.setModel(new DefaultTableModel(data, columns));
    }

    private void clearInputFields() {
        nameField.setText("");
        categoryField.setText("");
        locationField.setText("");
        quantityField.setText("");
        searchField.setText("");
    }

    private void styleButton(JButton button, Color bg, Color fg, Font font) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(font);
        button.setFocusPainted(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CommunityDonationTracker::new);
    }
}
