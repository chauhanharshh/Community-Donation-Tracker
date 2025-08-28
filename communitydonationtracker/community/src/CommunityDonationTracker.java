import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// Model Class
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

// GUI Class
public class CommunityDonationTracker {
    private JFrame frame;
    private JTable table;
    private JTextField nameField, categoryField, locationField, quantityField, searchField;
    private JComboBox<String> locationFilterBox, categoryFilterBox;
    private JButton editButton, deleteButton;
    private int selectedItemId = -1;
    private int nextId = 1;
    private List<Item> itemList = new ArrayList<>();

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

        // Input Panel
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

        // Filter Panel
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

        // Search Panel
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

        // Table
        table = new JTable();
        table.setFont(font);
        table.setRowHeight(25);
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

        // Button Actions
        addButton.addActionListener(e -> {
            String name = nameField.getText();
            String category = categoryField.getText();
            String location = locationField.getText();
            String quantityText = quantityField.getText();

            if (!name.isEmpty() && !category.isEmpty() && !location.isEmpty() && !quantityText.isEmpty()) {
                try {
                    int quantity = Integer.parseInt(quantityText);
                    Item newItem = new Item(nextId++, name, category, location, "available", quantity);
                    itemList.add(newItem);
                    JOptionPane.showMessageDialog(frame, "Item added for donation.");
                    clearInputFields();
                    refreshTable();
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
                    for (Item item : itemList) {
                        if (item.id == selectedItemId) {
                            item.name = nameField.getText();
                            item.category = categoryField.getText();
                            item.location = locationField.getText();
                            item.quantity = Integer.parseInt(quantityField.getText());
                        }
                    }
                    JOptionPane.showMessageDialog(frame, "Item updated.");
                    clearInputFields();
                    refreshTable();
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
                itemList.removeIf(item -> item.id == selectedItemId);
                JOptionPane.showMessageDialog(frame, "Item deleted.");
                clearInputFields();
                refreshTable();
                selectedItemId = -1;
            } else {
                JOptionPane.showMessageDialog(frame, "Select an item to delete.");
            }
        });

        filterButton.addActionListener(e -> {
            String location = (String) locationFilterBox.getSelectedItem();
            String category = (String) categoryFilterBox.getSelectedItem();
            List<Item> filteredItems = new ArrayList<>();
            for (Item item : itemList) {
                if (item.status.equals("available")
                        && (location.isEmpty() || item.location.equals(location))
                        && (category.isEmpty() || item.category.equals(category))) {
                    filteredItems.add(item);
                }
            }
            updateTable(filteredItems);
        });

        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim().toLowerCase();
            List<Item> matchedItems = new ArrayList<>();
            for (Item item : itemList) {
                if (item.name.toLowerCase().contains(keyword) && item.status.equals("available")) {
                    matchedItems.add(item);
                }
            }
            updateTable(matchedItems);
        });

        refreshTable();
        frame.setVisible(true);
    }

    private void refreshTable() {
        updateTable(itemList);
    }

    private void updateTable(List<Item> items) {
        String[] columns = {"ID", "Name", "Category", "Location", "Quantity", "Status"};
        String[][] data = new String[items.size()][6];
        int i = 0;
        for (Item item : items) {
            data[i][0] = String.valueOf(item.id);
            data[i][1] = item.name;
            data[i][2] = item.category;
            data[i][3] = item.location;
            data[i][4] = String.valueOf(item.quantity);
            data[i][5] = item.status;
            i++;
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
