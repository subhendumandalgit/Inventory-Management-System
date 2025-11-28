package src.swing;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventorySystem {

    // -------------------- FRAME & TABS --------------------
    private final JFrame frame = new JFrame("Inventory System");
    private final JTabbedPane tabPane = new JTabbedPane();

    // -------------------- INSERT TAB --------------------
    private final JPanel insertPanel = new JPanel();
    private final JLabel[] laInsert = new JLabel[2];
    private final JTextField[] tbInsert = new JTextField[2];
    private final GradientButton btInsert = new GradientButton("Save Record", new Color(70, 130, 180), new Color(100, 149, 237));

    // -------------------- DELETE TAB --------------------
    private final JPanel deletePanel = new JPanel();
    private final JLabel laDelete = new JLabel("Enter Product Name:");
    private final JTextField tbDelete = new JTextField();
    private final JLabel nameLabelDelete = new JLabel("Product Name:");
    private final JLabel priceLabelDelete = new JLabel("Product Price:");
    private final JTextField nameFieldDelete = new JTextField();
    private final JTextField priceFieldDelete = new JTextField();
    private final GradientButton btDelete = new GradientButton("Delete Record", new Color(220, 53, 69), new Color(255, 99, 132));

    // -------------------- UPDATE TAB --------------------
    private final JPanel updatePanel = new JPanel();
    private final JLabel laUpdate = new JLabel("Search Product Name:");
    private final JTextField tbUpdate = new JTextField();
    private final GradientButton btGetUpdate = new GradientButton("Get Record", new Color(70, 130, 180), new Color(100, 149, 237));
    private final GradientButton btUpdate = new GradientButton("Update Record", new Color(34, 139, 34), new Color(50, 205, 50));
    private final JPanel editPanelUpdate = new JPanel();
    private final JLabel[] laEdit = new JLabel[2];
    private final JTextField[] tbEdit = new JTextField[2];

    // -------------------- SHOW TAB --------------------
    private final JPanel showPanel = new JPanel();
    private final JLabel nameLabelShow = new JLabel("Product Name:");
    private final JTextField nameFieldShow = new JTextField();
    private final GradientButton showAllButton = new GradientButton("Show All", new Color(70, 130, 180), new Color(100, 149, 237));
    private final GradientButton resetButton = new GradientButton("Reset", new Color(220, 53, 69), new Color(255, 99, 132));
    private JTable tableShow;
    private final DefaultTableModel modelShow = new DefaultTableModel();

    // -------------------- DATABASE --------------------
    private Connection cn;
    private PreparedStatement psInsert, psCheckInsert, psSuggestionInsert;
    private PreparedStatement psDeleteStmt, psFetchDelete, psSuggestionDelete;
    private PreparedStatement psFetchUpdate, psUpdateStmt, psSuggestionUpdate;
    private PreparedStatement psAllShow, psSearchShow, psSuggestionShow;

    // -------------------- SUGGESTION POPUP --------------------
    private final JList<String> suggestionList = new JList<>();
    private final JScrollPane scrollPane = new JScrollPane(suggestionList);
    private final Popup[] activePopupInsert = new Popup[1];
    private final Popup[] activePopupDelete = new Popup[1];
    private final Popup[] activePopupUpdate = new Popup[1];
    private final Popup[] activePopupShow = new Popup[1];
    private boolean suggestionListenersInstalled = false;

    // -------------------- CONSTRUCTOR --------------------
    public InventorySystem() {
        setupFrame();
        dbConnection();
        initInsertTab();
        initDeleteTab();
        initUpdateTab();
        initShowTab();
        frame.setVisible(true);

        tabPane.addChangeListener(e -> {
            switch (tabPane.getSelectedIndex()) {
                case 0 -> tbInsert[0].requestFocusInWindow();
                case 1 -> tbDelete.requestFocusInWindow();
                case 2 -> tbUpdate.requestFocusInWindow();
                case 3 -> nameFieldShow.requestFocusInWindow();
            }
            hideAllPopups();
        });

        installSuggestionListListeners();
    }

    // -------------------- FRAME SETUP --------------------
    private void setupFrame() {
        frame.setSize(800, 650);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        frame.getContentPane().setBackground(new Color(245, 245, 245));
        tabPane.setBounds(10, 10, 765, 590);
        frame.add(tabPane);
    }

    // -------------------- INSERT TAB --------------------
    private void initInsertTab() {
        insertPanel.setLayout(null);
        insertPanel.setBackground(new Color(245, 245, 245));
        tabPane.addTab("Insert", insertPanel);

        String[] labels = {"Product Name", "Product Price"};
        Font font = new Font("Arial", Font.BOLD, 16);
        int y = 50;

        for (int i = 0; i < 2; i++) {
            laInsert[i] = new JLabel("Enter " + labels[i]);
            laInsert[i].setBounds(20, y, 200, 30);
            laInsert[i].setFont(font);
            insertPanel.add(laInsert[i]);

            tbInsert[i] = new JTextField();
            tbInsert[i].setBounds(220, y, 500, 30);
            tbInsert[i].setFont(font);
            tbInsert[i].setBackground(Color.WHITE);
            tbInsert[i].setBorder(new LineBorder(new Color(180, 180, 180), 1, true));
            insertPanel.add(tbInsert[i]);

            if (i == 0) setupSuggestionForField(tbInsert[0], psSuggestionInsert, activePopupInsert);

            // Enter key triggers Insert on last field
            if (i == 1) tbInsert[i].addActionListener(e -> insertProduct());

            y += 70;
        }

        btInsert.setBounds(250, y, 200, 35);
        insertPanel.add(btInsert);
        btInsert.addActionListener(e -> insertProduct());
    }

    private void insertProduct() {
        try {
            String name = tbInsert[0].getText().trim();
            String price = tbInsert[1].getText().trim();
            if (name.isEmpty() || price.isEmpty()) {
                showToast("⚠️ Please fill both fields!", 1000);
                return;
            }
            psCheckInsert.setString(1, name);
            ResultSet rs = psCheckInsert.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                showToast("⚠️ Product name already exists!", 1000);
                return;
            }

            psInsert.setString(1, name);
            psInsert.setString(2, price);
            psInsert.executeUpdate();

            showToast("✅ Product record saved successfully!", 1000);
            tbInsert[0].setText("");
            tbInsert[1].setText("");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // -------------------- DELETE TAB --------------------
    private void initDeleteTab() {
        deletePanel.setLayout(null);
        deletePanel.setBackground(new Color(245, 245, 245));
        tabPane.addTab("Delete", deletePanel);

        Font font = new Font("Arial", Font.BOLD, 16);
        laDelete.setBounds(30, 50, 200, 30);
        laDelete.setFont(font);
        deletePanel.add(laDelete);

        tbDelete.setBounds(230, 50, 500, 30);
        tbDelete.setFont(font);
        tbDelete.setBackground(Color.WHITE);
        tbDelete.setBorder(new LineBorder(new Color(180, 180, 180), 1, true));
        deletePanel.add(tbDelete);

        setupLabelAndField(nameLabelDelete, nameFieldDelete, 120, deletePanel, font);
        setupLabelAndField(priceLabelDelete, priceFieldDelete, 170, deletePanel, font);

        btDelete.setBounds(250, 250, 200, 35);
        deletePanel.add(btDelete);
        btDelete.addActionListener(e -> confirmAndDeleteProduct());

        setupSuggestionForField(tbDelete, psSuggestionDelete, activePopupDelete);
        tbDelete.getDocument().addDocumentListener((SimpleDocumentListener) e -> fetchDeleteDetails());

        // Enter key triggers delete
        tbDelete.addActionListener(e -> confirmAndDeleteProduct());
    }

    private void confirmAndDeleteProduct() {
        if (nameFieldDelete.getText().trim().isEmpty()) {
            showToast("⚠️ No product selected to delete!", 1000);
            return;
        }
        int option = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to delete this product?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (option == JOptionPane.YES_OPTION) {
            deleteProduct();
        }
    }

    private void deleteProduct() {
        try {
            String name = nameFieldDelete.getText().trim();
            psDeleteStmt.setString(1, name);
            int n = psDeleteStmt.executeUpdate();
            if (n >= 1) showToast("✅ Product deleted successfully!", 1000);
            else showToast("⚠️ Product does not exist.", 1000);

            tbDelete.setText("");
            nameFieldDelete.setText("");
            priceFieldDelete.setText("");
            hidePopup(activePopupDelete);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void setupLabelAndField(JLabel label, JTextField field, int y, JPanel panel, Font font) {
        label.setBounds(30, y, 150, 30);
        label.setFont(font);
        panel.add(label);

        field.setBounds(180, y, 550, 30);
        field.setFont(font);
        field.setEditable(false);
        field.setBackground(new Color(230, 230, 230));
        panel.add(field);
    }

    private void fetchDeleteDetails() {
        try {
            String input = tbDelete.getText().trim();
            if (input.isEmpty()) {
                nameFieldDelete.setText("");
                priceFieldDelete.setText("");
                return;
            }
            psFetchDelete.setString(1, input);
            ResultSet rs = psFetchDelete.executeQuery();
            if (rs.next()) {
                nameFieldDelete.setText(rs.getString("product_name"));
                priceFieldDelete.setText(rs.getString("product_price"));
            } else {
                nameFieldDelete.setText("");
                priceFieldDelete.setText("");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // -------------------- UPDATE TAB --------------------
    private void initUpdateTab() {
        updatePanel.setLayout(null);
        updatePanel.setBackground(new Color(245, 245, 245));
        tabPane.addTab("Update", updatePanel);

        Font font = new Font("Arial", Font.BOLD, 16);
        laUpdate.setBounds(30, 50, 200, 30);
        laUpdate.setFont(font);
        updatePanel.add(laUpdate);

        tbUpdate.setBounds(230, 50, 500, 30);
        tbUpdate.setFont(font);
        updatePanel.add(tbUpdate);

        btGetUpdate.setBounds(250, 100, 150, 35);
        updatePanel.add(btGetUpdate);

        setupEditPanel();

        btGetUpdate.addActionListener(e -> fetchUpdateDetails());
        btUpdate.addActionListener(e -> updateProduct());

        setupSuggestionForField(tbUpdate, psSuggestionUpdate, activePopupUpdate);

        tbUpdate.addActionListener(e -> fetchUpdateDetails());
    }

    private void setupEditPanel() {
        editPanelUpdate.setBounds(50, 150, 650, 200);
        editPanelUpdate.setVisible(false);
        editPanelUpdate.setLayout(null);
        updatePanel.add(editPanelUpdate);

        String[] labels = {"Product Name:", "Price:"};
        int y = 20;
        for (int i = 0; i < 2; i++) {
            laEdit[i] = new JLabel(labels[i]);
            laEdit[i].setBounds(20, y, 120, 30);
            laEdit[i].setFont(new Font("Arial", Font.PLAIN, 16));
            editPanelUpdate.add(laEdit[i]);

            tbEdit[i] = new JTextField();
            tbEdit[i].setBounds(150, y, 250, 30);
            tbEdit[i].setFont(new Font("Arial", Font.PLAIN, 16));
            editPanelUpdate.add(tbEdit[i]);
            y += 60;
        }

        btUpdate.setBounds(150, y, 150, 35);
        editPanelUpdate.add(btUpdate);

        tbEdit[1].addActionListener(e -> updateProduct()); // Enter key triggers update
    }

    private void fetchUpdateDetails() {
        try {
            String input = tbUpdate.getText().trim();
            if (input.isEmpty()) {
                showToast("⚠️ Please enter product name!", 1000);
                return;
            }
            psFetchUpdate.setString(1, input);
            ResultSet rs = psFetchUpdate.executeQuery();
            if (rs.next()) {
                editPanelUpdate.setVisible(true);
                tbEdit[0].setText(rs.getString("product_name"));
                tbEdit[1].setText(rs.getString("product_price"));
            } else {
                showToast("⚠️ Record does not exist", 1000);
                editPanelUpdate.setVisible(false);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateProduct() {
        try {
            String newName = tbEdit[0].getText().trim();
            String newPrice = tbEdit[1].getText().trim();
            String oldName = tbUpdate.getText().trim();
            if (newName.isEmpty() || newPrice.isEmpty()) {
                showToast("⚠️ Please fill both fields!", 1000);
                return;
            }
            psUpdateStmt.setString(1, newName);
            psUpdateStmt.setString(2, newPrice);
            psUpdateStmt.setString(3, oldName);
            int updated = psUpdateStmt.executeUpdate();
            if (updated > 0) showToast("✅ Record updated successfully!", 1000);
            else showToast("⚠️ Update failed.", 1000);
            editPanelUpdate.setVisible(false);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // -------------------- SHOW TAB --------------------
    private void initShowTab() {
        showPanel.setLayout(null);
        showPanel.setBackground(new Color(245, 245, 245));
        tabPane.addTab("Show", showPanel);

        Font font = new Font("Arial", Font.BOLD, 16);

        nameLabelShow.setBounds(30, 20, 140, 30);
        nameLabelShow.setFont(font);
        showPanel.add(nameLabelShow);

        nameFieldShow.setBounds(180, 20, 400, 30);
        nameFieldShow.setFont(font);
        nameFieldShow.setBackground(Color.WHITE);
        nameFieldShow.setBorder(new LineBorder(new Color(180, 180, 180), 1, true));
        showPanel.add(nameFieldShow);

        showAllButton.setBounds(300, 70, 120, 35);
        showPanel.add(showAllButton);
        resetButton.setBounds(450, 70, 120, 35);
        showPanel.add(resetButton);

        tableShow = new JTable(modelShow);
        tableShow.setRowHeight(25);
        tableShow.setGridColor(new Color(200, 200, 200));
        tableShow.setBackground(Color.WHITE);
        tableShow.setSelectionBackground(new Color(135, 206, 250));
        tableShow.setSelectionForeground(Color.BLACK);

        JTableHeader header = tableShow.getTableHeader();
        header.setBackground(new Color(70, 130, 180));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane tablePane = new JScrollPane(tableShow);
        tablePane.setBounds(30, 120, 680, 420);
        tablePane.setBorder(new LineBorder(new Color(180, 180, 180), 1, true));
        showPanel.add(tablePane);

        modelShow.addColumn("Product Name");
        modelShow.addColumn("Product Price");

        showAllButton.addActionListener(e -> populateShowData());
        resetButton.addActionListener(e -> {
            nameFieldShow.setText("");
            modelShow.setRowCount(0);
        });

        setupSuggestionForField(nameFieldShow, psSuggestionShow, activePopupShow);
        nameFieldShow.getDocument().addDocumentListener((SimpleDocumentListener) e -> liveSearchShow());
        nameFieldShow.addActionListener(e -> liveSearchShow());
    }

    private void populateShowData() {
        try {
            modelShow.setRowCount(0);
            ResultSet rs = psAllShow.executeQuery();
            while (rs.next()) {
                modelShow.addRow(new Object[]{rs.getString("product_name"), rs.getString("product_price")});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void liveSearchShow() {
        try {
            String name = nameFieldShow.getText().trim();
            modelShow.setRowCount(0);
            if (!name.isEmpty()) {
                psSearchShow.setString(1, "%" + name + "%");
                ResultSet rs = psSearchShow.executeQuery();
                while (rs.next()) {
                    modelShow.addRow(new Object[]{rs.getString("product_name"), rs.getString("product_price")});
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // -------------------- TOAST --------------------
    private void showToast(String message, int duration) {
        JDialog dialog = new JDialog(frame);
        dialog.setUndecorated(true);
        dialog.setAlwaysOnTop(true);
        dialog.setLayout(new BorderLayout());

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(40, 40, 40));
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        dialog.add(label, BorderLayout.CENTER);
        dialog.pack();

        int x = frame.getX() + (frame.getWidth() - dialog.getWidth()) / 2;
        int y = frame.getY() + (frame.getHeight() - dialog.getHeight()) / 2;
        dialog.setLocation(x, y);
        dialog.setVisible(true);

        new javax.swing.Timer(duration, evt -> dialog.dispose()).start();
    }

    // -------------------- DATABASE --------------------
    private void dbConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            cn = DriverManager.getConnection("jdbc:mysql://localhost:3308/mydb", "root", "12345");

            psInsert = cn.prepareStatement("INSERT INTO product(product_name, product_price) VALUES(?, ?)");
            psCheckInsert = cn.prepareStatement("SELECT COUNT(*) FROM product WHERE LOWER(product_name)=LOWER(?)");
            psSuggestionInsert = cn.prepareStatement("SELECT product_name FROM product WHERE LOWER(product_name) LIKE LOWER(?)");

            psDeleteStmt = cn.prepareStatement("DELETE FROM product WHERE LOWER(product_name)=LOWER(?)");
            psFetchDelete = cn.prepareStatement("SELECT * FROM product WHERE LOWER(product_name)=LOWER(?)");
            psSuggestionDelete = cn.prepareStatement("SELECT product_name FROM product WHERE LOWER(product_name) LIKE LOWER(?)");

            psFetchUpdate = cn.prepareStatement("SELECT * FROM product WHERE LOWER(product_name)=LOWER(?)");
            psUpdateStmt = cn.prepareStatement("UPDATE product SET product_name = ?, product_price = ? WHERE LOWER(product_name)=LOWER(?)");
            psSuggestionUpdate = cn.prepareStatement("SELECT product_name FROM product WHERE LOWER(product_name) LIKE LOWER(?)");

            psAllShow = cn.prepareStatement("SELECT * FROM product");
            psSearchShow = cn.prepareStatement("SELECT * FROM product WHERE LOWER(product_name) LIKE LOWER(?)");
            psSuggestionShow = cn.prepareStatement("SELECT product_name FROM product WHERE LOWER(product_name) LIKE LOWER(?)");

            System.out.println("✅ Connected to DB.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database connection failed: " + ex.getMessage());
        }
    }

    // -------------------- GRADIENT BUTTON --------------------
    static class GradientButton extends JButton {
        private final Color start, end, hoverStart, hoverEnd;
        private boolean hover = false;

        public GradientButton(String text, Color start, Color end) {
            super(text);
            this.start = start;
            this.end = end;
            this.hoverStart = start.brighter();
            this.hoverEnd = end.brighter();

            setContentAreaFilled(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Arial", Font.BOLD, 14));
            setBorder(BorderFactory.createEmptyBorder());

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true; repaint();
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false; repaint();
                    setCursor(Cursor.getDefaultCursor());
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color s = hover ? hoverStart : start;
            Color eC = hover ? hoverEnd : end;
            GradientPaint gp = new GradientPaint(0, 0, s, 0, getHeight(), eC);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            super.paintComponent(g);
            g2.dispose();
        }
    }

    // -------------------- DOCUMENT LISTENER SIMPLE --------------------
    @FunctionalInterface
    interface SimpleDocumentListener extends DocumentListener {
        void update(DocumentEvent e);
        @Override default void insertUpdate(DocumentEvent e) { update(e); }
        @Override default void removeUpdate(DocumentEvent e) { update(e); }
        @Override default void changedUpdate(DocumentEvent e) { update(e); }
    }

    // -------------------- SUGGESTION LIST LISTENERS --------------------
    private void installSuggestionListListeners() {
        suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String selected = suggestionList.getSelectedValue();
                if (selected != null) {
                    switch (tabPane.getSelectedIndex()) {
                        case 0 -> tbInsert[0].setText(selected);
                        case 1 -> tbDelete.setText(selected);
                        case 2 -> tbUpdate.setText(selected);
                        case 3 -> nameFieldShow.setText(selected);
                    }
                    hideAllPopups();
                }
            }
        });
    }

    private void setupSuggestionForField(JTextField field, PreparedStatement ps, Popup[] popupHolder) {
        field.getDocument().addDocumentListener((SimpleDocumentListener) e -> showSuggestions(field, ps, popupHolder));
    }

    private void showSuggestions(JTextField field, PreparedStatement ps, Popup[] popupHolder) {
        try {
            String input = field.getText().trim();
            hidePopup(popupHolder);
            if (input.isEmpty()) return;

            ps.setString(1, "%" + input + "%");
            ResultSet rs = ps.executeQuery();
            List<String> suggestions = new ArrayList<>();
            while (rs.next()) {
                suggestions.add(rs.getString(1));
            }

            if (!suggestions.isEmpty()) {
                suggestionList.setListData(suggestions.toArray(new String[0]));
                PopupFactory factory = PopupFactory.getSharedInstance();
                Point location = field.getLocationOnScreen();
                popupHolder[0] = factory.getPopup(field, scrollPane, location.x, location.y + field.getHeight());
                popupHolder[0].show();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void hidePopup(Popup[] popupHolder) {
        if (popupHolder[0] != null) {
            popupHolder[0].hide();
            popupHolder[0] = null;
        }
    }

    private void hideAllPopups() {
        hidePopup(activePopupInsert);
        hidePopup(activePopupDelete);
        hidePopup(activePopupUpdate);
        hidePopup(activePopupShow);
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(InventorySystem::new);
    }
}
