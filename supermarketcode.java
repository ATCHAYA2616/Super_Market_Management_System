package supermarket;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Map;
import java.util.LinkedHashMap;
import com.toedter.calendar.JDateChooser;   // <---- IMPORTANT
import java.time.LocalDate;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class SupermarketApp {

    static class DB {
        static Connection getConnection() throws SQLException {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }

            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/supermarketdemo?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    "root",
                    "ak2616"
            );
        }
    }


    static class LoginFrame extends JFrame {
        private final JTextField txtUser;
        private final JPasswordField txtPass;

        LoginFrame() {
            setTitle("Supermarket Management System - Login");
            setSize(420, 240);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);

            JPanel p = new JPanel(new BorderLayout(10,10));
            p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

            JPanel form = new JPanel(new GridLayout(2,2,8,8));
            form.add(new JLabel("Username:"));
            txtUser = new JTextField();
            form.add(txtUser);
            form.add(new JLabel("Password:"));
            txtPass = new JPasswordField();
            form.add(txtPass);

            JButton btnLogin = new JButton("Login");
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottom.add(btnLogin);

            p.add(form, BorderLayout.CENTER);
            p.add(bottom, BorderLayout.SOUTH);
            add(p);

            btnLogin.addActionListener(e -> doLogin());
            getRootPane().setDefaultButton(btnLogin);
        }

        private void doLogin() {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword()).trim();
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password.");
                return;
            }

            try (Connection c = DB.getConnection()) {
                PreparedStatement ps = c.prepareStatement("SELECT role FROM users WHERE username=? AND password=?");
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    String role = rs.getString("role");
                    dispose();
                    openDashboard(role, username);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
            }
        }
    }

    static void openDashboard(String role, String username) {
        switch (role.toUpperCase()) {
            case "ADMIN":
                new AdminDashboard(username).setVisible(true);
                break;
            case "MANAGER":
                new ManagerDashboard(username).setVisible(true);
                break;
            case "SUPPLIER":
                new SupplierDashboard(username).setVisible(true);
                break;
            case "CASHIER":
                new CashierDashboard(username).setVisible(true);
                break;
            default:
                JOptionPane.showMessageDialog(null, "Unknown role: " + role);
        }
    }

    static class AdminDashboard extends JFrame {
        private final JPanel rightPanel;
        private final String adminUser;

        AdminDashboard(String adminUser) {
            this.adminUser = adminUser;
            setTitle("ADMIN CONTROL PANEL - " + adminUser);
            setSize(1000, 650);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLayout(new BorderLayout(8,8));

            JPanel menu = new JPanel();
            menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
            menu.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
            JButton btnManageUsers = createMenuButton("Manage Users");
            JButton btnStockControl = createMenuButton("Stock Control");
            JButton btnReports = createMenuButton("System Reports");
            JButton btnNotifications = createMenuButton("Notifications");
            JButton btnLogout = createMenuButton("Logout");

            menu.add(btnManageUsers);
            menu.add(Box.createVerticalStrut(6));
            menu.add(btnStockControl);
            menu.add(Box.createVerticalStrut(6));
            menu.add(btnReports);
            menu.add(Box.createVerticalStrut(6));
            menu.add(btnNotifications);
            menu.add(Box.createVerticalStrut(6));
            menu.add(Box.createVerticalStrut(12));
            menu.add(btnLogout);

            add(menu, BorderLayout.WEST);

            rightPanel = new JPanel(new BorderLayout());
            rightPanel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
            add(rightPanel, BorderLayout.CENTER);

            showWelcome();

            btnManageUsers.addActionListener(e -> showUserMenu());
            btnStockControl.addActionListener(e -> showStockMenu());
            btnReports.addActionListener(e -> showReportsMenu());
            btnNotifications.addActionListener(e -> showNotificationsMenu());
            btnLogout.addActionListener(e -> dispose());
        }

        private JButton createMenuButton(String text) {
            JButton b = new JButton(text);
            b.setMaximumSize(new Dimension(200, 44));
            return b;
        }

        private void showWelcome() {
            rightPanel.removeAll();
            JLabel l = new JLabel("<html><h2>Welcome, Administrator</h2><p>Select a menu item on the left.</p></html>");
            rightPanel.add(l, BorderLayout.NORTH);
            rightPanel.revalidate();
            rightPanel.repaint();
        }

        private void showUserMenu() {
            rightPanel.removeAll();
            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setBorder(BorderFactory.createTitledBorder("USER MANAGEMENT"));

            JButton add = new JButton("Add User");
            JButton update = new JButton("Update User");
            JButton del = new JButton("Delete User");
            JButton assign = new JButton("Assign Role");
            JButton view = new JButton("View All Users");

            p.add(add); p.add(Box.createVerticalStrut(8));
            p.add(update); p.add(Box.createVerticalStrut(8));
            p.add(del); p.add(Box.createVerticalStrut(8));
            p.add(assign); p.add(Box.createVerticalStrut(8));
            p.add(view);

            rightPanel.add(p, BorderLayout.NORTH);
            rightPanel.revalidate();
            rightPanel.repaint();

            add.addActionListener(e -> new AddUserWindow(this).setVisible(true));
            update.addActionListener(e -> new UpdateUserWindow(this).setVisible(true));
            del.addActionListener(e -> new DeleteUserWindow(this).setVisible(true));
            assign.addActionListener(e -> new AssignRoleWindow(this).setVisible(true));
            view.addActionListener(e -> showAllUsers());
        }

        private void showAllUsers() {
            DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Username","Role"},0);
            try (Connection c = DB.getConnection()) {
                ResultSet rs = c.createStatement().executeQuery("SELECT id,username,role FROM users");
                while (rs.next()) {
                    model.addRow(new Object[]{rs.getInt("id"), rs.getString("username"), rs.getString("role")});
                }
            } catch (Exception ex) { ex.printStackTrace(); }
            JTable table = new JTable(model);
            JOptionPane.showMessageDialog(this, new JScrollPane(table), "All Users", JOptionPane.INFORMATION_MESSAGE);
        }

        private void showStockMenu() {
            rightPanel.removeAll();
            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setBorder(BorderFactory.createTitledBorder("STOCK CONTROL"));

            JButton view = new JButton("View All Products");
            JButton add = new JButton("Add New Product");
            JButton update = new JButton("Update Product");
            JButton del = new JButton("Delete Product");

            p.add(view); p.add(Box.createVerticalStrut(8));
            p.add(add); p.add(Box.createVerticalStrut(8));
            p.add(update); p.add(Box.createVerticalStrut(8));
            p.add(del);

            rightPanel.add(p, BorderLayout.NORTH);
            rightPanel.revalidate();
            rightPanel.repaint();

            view.addActionListener(e -> new ViewProductsWindow(this).setVisible(true));
            add.addActionListener(e -> new AddProductWindow(this).setVisible(true));
            update.addActionListener(e -> new UpdateProductWindow(this).setVisible(true));
            del.addActionListener(e -> new DeleteProductWindow(this).setVisible(true));
        }

        private void showReportsMenu() {
            rightPanel.removeAll();
            rightPanel.setLayout(new BorderLayout());

            JPanel filterPanel = new JPanel();
            String[] options = {"Daily", "Weekly", "Monthly"};
            JComboBox<String> filterBox = new JComboBox<>(options);

            filterPanel.add(new JLabel("Select Report Range: "));
            filterPanel.add(filterBox);

            rightPanel.add(filterPanel, BorderLayout.NORTH);

            JPanel chartsContainer = new JPanel(new GridLayout(2, 2, 10, 10));
            rightPanel.add(chartsContainer, BorderLayout.CENTER);

            loadReports("Daily", chartsContainer);

            filterBox.addActionListener(e ->
                    loadReports(filterBox.getSelectedItem().toString(), chartsContainer)
            );

            rightPanel.revalidate();
            rightPanel.repaint();
        }



        private void loadReports(String range, JPanel chartsContainer) {
            chartsContainer.removeAll();

            String dateFilter = "";

            if (range.equals("Daily")) {
                dateFilter = "WHERE DATE(s.sale_date) = CURDATE()";
            } else if (range.equals("Weekly")) {
                dateFilter = "WHERE YEARWEEK(s.sale_date) = YEARWEEK(CURDATE())";
            } else if (range.equals("Monthly")) {
                dateFilter = "WHERE MONTH(s.sale_date) = MONTH(CURDATE()) " +
                             "AND YEAR(s.sale_date) = YEAR(CURDATE())";
            }


            DefaultCategoryDataset qtyLineData = new DefaultCategoryDataset();
            DefaultPieDataset qtyPieData = new DefaultPieDataset();

            try (Connection c = DB.getConnection()) {
                String sql = "SELECT p.product_name, SUM(si.quantity) AS qty " +
                        "FROM sales s " +
                        "JOIN sale_items si ON s.sale_id = si.sale_id " +
                        "JOIN products p ON si.product_id = p.product_id " +
                        dateFilter +
                        " GROUP BY p.product_id";

                ResultSet rs = c.createStatement().executeQuery(sql);

                while (rs.next()) {
                    String name = rs.getString("product_name");
                    int qty = rs.getInt("qty");

                    qtyLineData.addValue(qty, "Quantity", name);
                    qtyPieData.setValue(name, qty);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            chartsContainer.add(new ChartPanel(
                    ChartFactory.createLineChart(
                            "Quantity Trend (" + range + ")",
                            "Product",
                            "Quantity",
                            qtyLineData,
                            PlotOrientation.VERTICAL,
                            false, true, false
                    )
            ));

            chartsContainer.add(new ChartPanel(
                    ChartFactory.createPieChart(
                            "Quantity Distribution (" + range + ")",
                            qtyPieData,
                            true, true, false
                    )
            ));

            DefaultCategoryDataset priceLineData = new DefaultCategoryDataset();
            DefaultPieDataset pricePieData = new DefaultPieDataset();

            try (Connection c = DB.getConnection()) {
                String sql = "SELECT p.product_name, SUM(si.price * si.quantity) AS total_price " +
                        "FROM sales s " +
                        "JOIN sale_items si ON s.sale_id = si.sale_id " +
                        "JOIN products p ON si.product_id = p.product_id " +
                        dateFilter +
                        " GROUP BY p.product_id";

                ResultSet rs = c.createStatement().executeQuery(sql);

                while (rs.next()) {
                    String name = rs.getString("product_name");
                    double price = rs.getDouble("total_price");

                    priceLineData.addValue(price, "Price", name);
                    pricePieData.setValue(name, price);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            chartsContainer.add(new ChartPanel(
                    ChartFactory.createLineChart(
                            "Price Trend (" + range + ")",
                            "Product",
                            "Total Price",
                            priceLineData,
                            PlotOrientation.VERTICAL,
                            false, true, false
                    )
            ));

            chartsContainer.add(new ChartPanel(
                    ChartFactory.createPieChart(
                            "Price Distribution (" + range + ")",
                            pricePieData,
                            true, true, false
                    )
            ));

            chartsContainer.revalidate();
            chartsContainer.repaint();
        }

        private void showNotificationsMenu() {
            rightPanel.removeAll();
            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setBorder(BorderFactory.createTitledBorder("NOTIFICATIONS"));

            JButton low = new JButton("Low Stock Alerts");
            JButton exp = new JButton("Expiry Alerts");
            JButton supplier = new JButton("Supplier Confirmations");

            p.add(low); 
            p.add(Box.createVerticalStrut(8)); 
            p.add(exp);
            p.add(Box.createVerticalStrut(8)); 
            p.add(supplier);

            rightPanel.add(p, BorderLayout.NORTH);
            rightPanel.revalidate();
            rightPanel.repaint();

            low.addActionListener(e -> showLowStockAlerts());
            exp.addActionListener(e -> showExpiryAlerts());
            supplier.addActionListener(e -> showSupplierConfirmations());
        }

        
        private void showExpiryAlerts() {
            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"Product", "Expiry Date", "Status"}, 0);

            java.sql.Date today = new java.sql.Date(System.currentTimeMillis());

            try (Connection c = DB.getConnection()) {

                PreparedStatement ps = c.prepareStatement(
                    "SELECT product_name, expiry_date FROM products WHERE expiry_date IS NOT NULL"
                );

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    String name = rs.getString("product_name");
                    java.sql.Date exp = rs.getDate("expiry_date");

                    String status;

                    if (exp.before(today)) {
                        status = "EXPIRED";
                    } 
                    else {
                        long diff = exp.getTime() - today.getTime();
                        long days = diff / (1000 * 60 * 60 * 24);

                        if (days <= 5) status = "Expiring Soon (" + days + " days)";
                        else status = "OK";
                    }

                    // Add only expired or expiring soon
                    if (!status.equals("OK")) {
                        model.addRow(new Object[]{name, exp, status});
                    }
                }

            } catch (Exception ex) { 
                ex.printStackTrace(); 
            }

            JTable table = new JTable(model);
            JOptionPane.showMessageDialog(
                    this, 
                    new JScrollPane(table), 
                    "Expiry Alerts", 
                    JOptionPane.WARNING_MESSAGE
            );

            // Immediate popup if something is expired
            if (model.getRowCount() > 0) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    String status = model.getValueAt(i, 2).toString();
                    if (status.contains("EXPIRED")) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Some products are already EXPIRED!",
                                "URGENT WARNING",
                                JOptionPane.ERROR_MESSAGE
                        );
                        break;
                    }
                }
            }
        }


        private void showLowStockAlerts() {
            DefaultTableModel model = new DefaultTableModel(new String[]{"Product","Qty","Reorder"},0);
            try (Connection c = DB.getConnection()) {
                ResultSet rs = c.createStatement().executeQuery("SELECT product_name,quantity,reorder_level FROM products WHERE quantity <= reorder_level");
                while (rs.next()) model.addRow(new Object[]{rs.getString("product_name"), rs.getInt("quantity"), rs.getInt("reorder_level")});
            } catch (Exception ex) { ex.printStackTrace(); }
            JTable table = new JTable(model);
            JOptionPane.showMessageDialog(this, new JScrollPane(table), "Low Stock Alerts", JOptionPane.INFORMATION_MESSAGE);
        }

        private void showSupplierConfirmations() {
            DefaultTableModel model = new DefaultTableModel(new String[]{"Product","Qty","Status"},0);
            try (Connection c = DB.getConnection()) {
                ResultSet rs = c.createStatement().executeQuery("SELECT product_name,quantity,status FROM orders WHERE status='COMPLETED'");
                while (rs.next()) model.addRow(new Object[]{rs.getString("product_name"), rs.getInt("quantity"), rs.getString("status")});
            } catch (Exception ex) { ex.printStackTrace(); }
            JTable table = new JTable(model);
            JOptionPane.showMessageDialog(this, new JScrollPane(table), "Supplier Confirmations", JOptionPane.INFORMATION_MESSAGE);
        }

       
    }

    static class AddUserWindow extends JFrame {
        AddUserWindow(JFrame owner) {
            setTitle("Add User");
            setSize(380,300);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(5,2,8,8));
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JTextField username = new JTextField();
            JTextField password = new JTextField();
            JComboBox<String> role = new JComboBox<>(new String[]{"ADMIN","MANAGER","CASHIER","SUPPLIER"});

            add(new JLabel("Username:")); add(username);
            add(new JLabel("Password:")); add(password);
            add(new JLabel("Role:")); add(role);

            JButton addBtn = new JButton("Add");
            JButton cancel = new JButton("Cancel");
            add(addBtn); add(cancel);

            addBtn.addActionListener(e -> {
                String u = username.getText().trim();
                String p = password.getText().trim();
                String r = (String) role.getSelectedItem();
                if (u.isEmpty() || p.isEmpty()) { JOptionPane.showMessageDialog(this,"Enter values"); return; }
                try (Connection c = DB.getConnection()) {
                    PreparedStatement ps = c.prepareStatement("INSERT INTO users(username,password,role) VALUES(?,?,?)");
                    ps.setString(1,u); ps.setString(2,p); ps.setString(3,r);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this,"User added");
                    dispose();
                } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
            });

            cancel.addActionListener(e -> dispose());
        }
    }

    static class UpdateUserWindow extends JFrame {
        UpdateUserWindow(JFrame owner) {
            setTitle("Update User");
            setSize(420,300);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(5,2,8,8));
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JTextField uid = new JTextField();
            JTextField username = new JTextField();
            JTextField password = new JTextField();
            JComboBox<String> role = new JComboBox<>(new String[]{"ADMIN","MANAGER","CASHIER","SUPPLIER"});

            add(new JLabel("User ID to update:")); add(uid);
            add(new JLabel("New Username:")); add(username);
            add(new JLabel("New Password:")); add(password);
            add(new JLabel("New Role:")); add(role);

            JButton upd = new JButton("Update"); add(upd);
            JButton cancel = new JButton("Cancel"); add(cancel);

            upd.addActionListener(e -> {
                try (Connection c = DB.getConnection()) {
                    PreparedStatement ps = c.prepareStatement("UPDATE users SET username=?, password=?, role=? WHERE id=?");
                    ps.setString(1, username.getText().trim());
                    ps.setString(2, password.getText().trim());
                    ps.setString(3, (String) role.getSelectedItem());
                    ps.setInt(4, Integer.parseInt(uid.getText().trim()));
                    int n = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, n>0? "Updated":"No such user ID");
                    dispose();
                } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
            });

            cancel.addActionListener(e -> dispose());
        }
    }

    static class DeleteUserWindow extends JFrame {
        DeleteUserWindow(JFrame owner) {
            setTitle("Delete User");
            setSize(320,160);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(2,2,8,8));
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JTextField uid = new JTextField();
            add(new JLabel("User ID to delete:")); add(uid);
            JButton del = new JButton("Delete"); add(del);
            JButton cancel = new JButton("Cancel"); add(cancel);

            del.addActionListener(e -> {
                try (Connection c = DB.getConnection()) {
                    PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id=?");
                    ps.setInt(1, Integer.parseInt(uid.getText().trim()));
                    int n = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, n>0? "Deleted":"No such user");
                    dispose();
                } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
            });

            cancel.addActionListener(e -> dispose());
        }
    }

    static class AssignRoleWindow extends JFrame {
        AssignRoleWindow(JFrame owner) {
            setTitle("Assign Role");
            setSize(360,180);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(3,2,8,8));
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JTextField uid = new JTextField();
            JComboBox<String> role = new JComboBox<>(new String[]{"ADMIN","MANAGER","CASHIER","SUPPLIER"});

            add(new JLabel("User ID:")); add(uid);
            add(new JLabel("Role:")); add(role);

            JButton ok = new JButton("Assign"); add(ok);
            JButton cancel = new JButton("Cancel"); add(cancel);

            ok.addActionListener(e -> {
                try (Connection c = DB.getConnection()) {
                    PreparedStatement ps = c.prepareStatement("UPDATE users SET role=? WHERE id=?");
                    ps.setString(1, (String) role.getSelectedItem());
                    ps.setInt(2, Integer.parseInt(uid.getText().trim()));
                    int n = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, n>0? "Assigned":"No such user");
                    dispose();
                } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
            });

            cancel.addActionListener(e -> dispose());
        }
    }

    static class ResetPasswordWindow extends JFrame {
        ResetPasswordWindow(JFrame owner) {
            setTitle("Reset User Password");
            setSize(360,180);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(3,2,8,8));
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JTextField uid = new JTextField();
            JTextField newPwd = new JTextField();

            add(new JLabel("User ID:")); add(uid);
            add(new JLabel("New Password:")); add(newPwd);

            JButton ok = new JButton("Reset"); add(ok);
            JButton cancel = new JButton("Cancel"); add(cancel);

            ok.addActionListener(e -> {
                try (Connection c = DB.getConnection()) {
                    PreparedStatement ps = c.prepareStatement("UPDATE users SET password=? WHERE id=?");
                    ps.setString(1, newPwd.getText().trim());
                    ps.setInt(2, Integer.parseInt(uid.getText().trim()));
                    int n = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, n>0? "Password reset":"No such user");
                    dispose();
                } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
            });

            cancel.addActionListener(e -> dispose());
        }
    }

    static class ViewProductsWindow extends JFrame {
        ViewProductsWindow(JFrame owner) {
            setTitle("All Products");
            setSize(800,450);
            setLocationRelativeTo(owner);

            String[] cols = {"ID","Name","Category","Price","Qty","Reorder","Expiry"};
            DefaultTableModel model = new DefaultTableModel(cols,0);
            JTable table = new JTable(model);
            JScrollPane sp = new JScrollPane(table);
            add(sp);

            try (Connection c = DB.getConnection()) {
                ResultSet rs = c.createStatement().executeQuery("SELECT * FROM products");
                while (rs.next()) {
                    model.addRow(new Object[] {
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getInt("quantity"),
                            rs.getInt("reorder_level"),
                            rs.getDate("expiry_date")
                    });
                }
            } catch (Exception ex) { ex.printStackTrace(); }

            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        }
    }

    

    static class AddProductWindow extends JFrame {
        AddProductWindow(JFrame owner) {
            setTitle("Add Product");
            setSize(420,380);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(7,2,8,8));
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JTextField name = new JTextField();

            String[] categories = new String[]{
                    "Grocery","Beverages","Dairy","Bakery",
                    "Fruits & Vegetables","Frozen","Personal Care",
                    "Household","Snacks","Confectionery","Pharmacy"
            };
            JComboBox<String> catCombo = new JComboBox<>(categories);

            JTextField price = new JTextField();

            JSpinner qtySpinner = new JSpinner(
                    new SpinnerNumberModel(1, 0, Integer.MAX_VALUE, 1)
            );
            JSpinner reorderSpinner = new JSpinner(
                    new SpinnerNumberModel(5, 0, Integer.MAX_VALUE, 1)
            );

            JDateChooser expiryDateChooser = new JDateChooser();
            expiryDateChooser.setDateFormatString("yyyy-MM-dd");   // format like websites
            expiryDateChooser.setDate(new java.util.Date());        // default: today

            add(new JLabel("Name:")); add(name);
            add(new JLabel("Category:")); add(catCombo);
            add(new JLabel("Price:")); add(price);
            add(new JLabel("Quantity:")); add(qtySpinner);
            add(new JLabel("Reorder Level:")); add(reorderSpinner);
            add(new JLabel("Expiry Date:")); add(expiryDateChooser);

            JButton ok = new JButton("Add"); add(ok);
            JButton cancel = new JButton("Cancel"); add(cancel);

            ok.addActionListener(e -> {
                try (Connection c = DB.getConnection()) {

                    java.util.Date selected = expiryDateChooser.getDate();
                    if (selected == null) {
                        JOptionPane.showMessageDialog(this, "Please select expiry date!");
                        return;
                    }


                    java.util.Date today = new java.util.Date();
                    if (!selected.after(today)) {
                        JOptionPane.showMessageDialog(
                            this,
                            "Expiry date must be AFTER today!",
                            "Invalid Date",
                            JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }
                 

                    PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO products(product_name,category,price,quantity,reorder_level,expiry_date) VALUES(?,?,?,?,?,?)"
                    );

                    ps.setString(1, name.getText().trim());
                    ps.setString(2, (String) catCombo.getSelectedItem());
                    ps.setDouble(3, Double.parseDouble(price.getText().trim()));
                    ps.setInt(4, (Integer) qtySpinner.getValue());
                    ps.setInt(5, (Integer) reorderSpinner.getValue());
                    ps.setDate(6, new java.sql.Date(selected.getTime()));

                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Product added");
                    dispose();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            });

            cancel.addActionListener(e -> dispose());
        }
    }

    static class UpdateProductWindow extends JFrame {
        UpdateProductWindow(JFrame owner) {
            setTitle("Update Product");
            setSize(420,260);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(4,2,8,8));
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JTextField id = new JTextField();

            // Price left as text to allow decimals, qty as spinner
            JTextField price = new JTextField();
            JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 0, Integer.MAX_VALUE, 1));

            add(new JLabel("Product ID:")); add(id);
            add(new JLabel("New Price:")); add(price);
            add(new JLabel("New Quantity:")); add(qtySpinner);

            JButton ok = new JButton("Update"); add(ok);
            JButton cancel = new JButton("Cancel"); add(cancel);

            ok.addActionListener(e -> {
                try (Connection c = DB.getConnection()) {
                    PreparedStatement ps = c.prepareStatement("UPDATE products SET price=?, quantity=? WHERE product_id=?");
                    ps.setDouble(1, Double.parseDouble(price.getText().trim()));
                    ps.setInt(2, (Integer) qtySpinner.getValue());
                    ps.setInt(3, Integer.parseInt(id.getText().trim()));
                    int n = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, n>0? "Updated":"No such product");
                    dispose();
                } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
            });

            cancel.addActionListener(e -> dispose());
        }
    }

    static class DeleteProductWindow extends JFrame {
        DeleteProductWindow(JFrame owner) {
            setTitle("Delete Product");
            setSize(340,140);
            setLocationRelativeTo(owner);
            setLayout(new GridLayout(2,2,8,8));
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JTextField id = new JTextField();
            add(new JLabel("Product ID to delete:")); add(id);
            JButton del = new JButton("Delete"); add(del);
            JButton cancel = new JButton("Cancel"); add(cancel);

            del.addActionListener(e -> {
                try (Connection c = DB.getConnection()) {
                    PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE product_id=?");
                    ps.setInt(1, Integer.parseInt(id.getText().trim()));
                    int n = ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, n>0? "Deleted":"No such product");
                    dispose();
                } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
            });

            cancel.addActionListener(e -> dispose());
        }
    }
    
       static class LoginWindow extends JFrame {

           JTextField txtUser;
           JPasswordField txtPass;

           LoginWindow() {
               setTitle("Supermarket Login");
               setSize(400, 300);
               setLocationRelativeTo(null);
               setDefaultCloseOperation(EXIT_ON_CLOSE);
               setLayout(new GridLayout(4, 1, 10, 10));

               JLabel title = new JLabel("LOGIN", SwingConstants.CENTER);
               title.setFont(new Font("Arial", Font.BOLD, 22));
               add(title);

               JPanel p1 = new JPanel();
               p1.add(new JLabel("Username:"));
               txtUser = new JTextField(15);
               p1.add(txtUser);
               add(p1);

               JPanel p2 = new JPanel();
               p2.add(new JLabel("Password:"));
               txtPass = new JPasswordField(15);
               p2.add(txtPass);
               add(p2);

               JButton btnLogin = new JButton("Login");
               add(btnLogin);

               btnLogin.addActionListener(e -> login());
           }

           private void login() {
               String u = txtUser.getText().trim();
               String p = new String(txtPass.getPassword());

               if (u.isEmpty() || p.isEmpty()) {
                   JOptionPane.showMessageDialog(this, "Enter username & password");
                   return;
               }

               try (Connection c = DB.getConnection()) {
                   PreparedStatement ps = c.prepareStatement(
                       "SELECT role FROM users WHERE username=? AND password=?"
                   );
                   ps.setString(1, u);
                   ps.setString(2, p);
                   ResultSet rs = ps.executeQuery();

                   if (rs.next()) {
                       String role = rs.getString("role");

                       JOptionPane.showMessageDialog(this, "Login Successful");

                       dispose();

                       switch (role) {

                           case "ADMIN":
                               new AdminDashboard(u).setVisible(true);
                               break;

                           case "MANAGER":
                               new ManagerDashboard(u).setVisible(true);
                               break;

                           case "CASHIER":
                               new CashierDashboard(u).setVisible(true);
                               break;

                           default:
                               JOptionPane.showMessageDialog(this, "Unknown role!");
                       }
                   } else {
                       JOptionPane.showMessageDialog(this, "Invalid credentials");
                   }

               } catch (Exception ex) {
                   ex.printStackTrace();
               }
           }
       }


       static class ManagerDashboard extends JFrame {

           private final String manager;

           ManagerDashboard(String manager) {
               this.manager = manager;
               setTitle("MANAGER - " + manager);
               setSize(400, 350);
               setLocationRelativeTo(null);
               setDefaultCloseOperation(EXIT_ON_CLOSE);
               setLayout(new GridLayout(5, 1, 10, 10));

               JButton btnProducts = new JButton("Products Details");
               JButton btnReorder = new JButton("Reorder Selected");
               JButton btnReports = new JButton("Generate Reports");
               JButton btnLogout = new JButton("Logout");

               add(btnProducts);
               add(btnReorder);
               add(btnReports);
               add(btnLogout);


               btnProducts.addActionListener(e -> new ProductsWindow().setVisible(true));

               btnReorder.addActionListener(e -> placeOrder());

               btnReports.addActionListener(e -> new ReportWindow().setVisible(true));

               btnLogout.addActionListener(e -> {
                   dispose();
               });
           }


           private void placeOrder() {
               String name = JOptionPane.showInputDialog(this, "Product to reorder:");
               String qty = JOptionPane.showInputDialog(this, "Quantity:");
               if (name == null || qty == null) return;

               try (Connection c = DB.getConnection()) {
                   PreparedStatement ps = c.prepareStatement(
                       "INSERT INTO orders(product_name,quantity,status,ordered_by) VALUES(?,?,?,?)"
                   );
                   ps.setString(1, name.trim());
                   ps.setInt(2, Integer.parseInt(qty.trim()));
                   ps.setString(3, "PENDING");
                   ps.setString(4, manager);
                   ps.executeUpdate();

                   JOptionPane.showMessageDialog(this, "Order placed successfully!");
               } catch (Exception ex) {
                   ex.printStackTrace();
                   JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
               }
           }


           static class ProductsWindow extends JFrame {

               ProductsWindow() {
                   setTitle("Products Details");
                   setSize(750, 500);
                   setLocationRelativeTo(null);
                   setLayout(new BorderLayout());

                   String[] cols = {"Product Name", "Quantity", "Reorder Level", "Status"};
                   DefaultTableModel model = new DefaultTableModel(cols, 0);
                   JTable table = new JTable(model);
                   table.setRowHeight(28);

                   add(new JScrollPane(table), BorderLayout.CENTER);

                   try (Connection c = DB.getConnection()) {
                       String sql = "SELECT product_name, quantity, reorder_level FROM products";
                       ResultSet rs = c.createStatement().executeQuery(sql);

                       while (rs.next()) {
                           String name = rs.getString("product_name");
                           int qty = rs.getInt("quantity");
                           int rl = rs.getInt("reorder_level");

                           String status = (qty <= rl) ? "LOW STOCK" : "OK";

                           model.addRow(new Object[]{name, qty, rl, status});
                       }
                   } catch (Exception ex) {
                       JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                   }
               }
           }


           static class ReportWindow extends JFrame {

               JComboBox<String> cbPeriod;
               JPanel chartPanel;

               ReportWindow() {
                   setTitle("Reports");
                   setSize(900, 600);
                   setLocationRelativeTo(null);
                   setLayout(new BorderLayout(10, 10));

                   JPanel top = new JPanel(new FlowLayout());
                   top.add(new JLabel("Period: "));
                   cbPeriod = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
                   top.add(cbPeriod);

                   JButton btnQtyLine = new JButton("Qty Line");
                   JButton btnQtyPie = new JButton("Qty Pie");
                   JButton btnRevLine = new JButton("Revenue Line");
                   JButton btnRevPie = new JButton("Revenue Pie");

                   top.add(btnQtyLine);
                   top.add(btnQtyPie);
                   top.add(btnRevLine);
                   top.add(btnRevPie);

                   add(top, BorderLayout.NORTH);

                   chartPanel = new JPanel(new BorderLayout());
                   add(chartPanel, BorderLayout.CENTER);

                   btnQtyLine.addActionListener(e ->
                       showLineChart("Quantity Sold", fetchData(true))
                   );
                   btnQtyPie.addActionListener(e ->
                       showPieChart("Quantity Sold", fetchData(true))
                   );
                   btnRevLine.addActionListener(e ->
                       showLineChart("Revenue Generated", fetchData(false))
                   );
                   btnRevPie.addActionListener(e ->
                       showPieChart("Revenue Generated", fetchData(false))
                   );
               }


               Map<String, Number> fetchData(boolean wantQty) {
                   Map<String, Number> map = new LinkedHashMap<>();
                   try (Connection c = DB.getConnection()) {

                       LocalDate start;
                       String period = cbPeriod.getSelectedItem().toString();

                       if (period.equals("Weekly"))      start = LocalDate.now().minusDays(7);
                       else if (period.equals("Monthly")) start = LocalDate.now().minusDays(30);
                       else                                start = LocalDate.now();

                       java.sql.Date s = java.sql.Date.valueOf(start);

                       String sql = "SELECT p.product_name, SUM(si.quantity) AS qty, " +
                                    "SUM(si.quantity * si.price) AS revenue " +
                                    "FROM sale_items si " +
                                    "JOIN sales s ON si.sale_id = s.sale_id " +
                                    "JOIN products p ON p.product_id = si.product_id " +
                                    "WHERE s.sale_date >= ? " +
                                    "GROUP BY p.product_id";

                       PreparedStatement ps = c.prepareStatement(sql);
                       ps.setDate(1, s);
                       ResultSet rs = ps.executeQuery();

                       while (rs.next()) {
                           String name = rs.getString("product_name");
                           long qty = rs.getLong("qty");
                           double rev = rs.getDouble("revenue");

                           map.put(name, wantQty ? qty : rev);
                       }
                   } catch (Exception e) {
                       e.printStackTrace();
                   }
                   return map;
               }



               void showLineChart(String title, Map<String, Number> data) {
                   DefaultCategoryDataset ds = new DefaultCategoryDataset();
                   data.forEach((k, v) -> ds.addValue(v, title, k));

                   JFreeChart chart = ChartFactory.createLineChart(
                       title, "Products", "Value", ds, PlotOrientation.VERTICAL, true, true, false
                   );

                   updateChart(chart);
               }

               void showPieChart(String title, Map<String, Number> data) {
                   DefaultPieDataset ds = new DefaultPieDataset();
                   data.forEach(ds::setValue);

                   JFreeChart chart = ChartFactory.createPieChart(
                       title, ds, true, true, false
                   );

                   updateChart(chart);
               }

               void updateChart(JFreeChart chart) {
                   chartPanel.removeAll();
                   chartPanel.add(new ChartPanel(chart), BorderLayout.CENTER);
                   chartPanel.revalidate();
                   chartPanel.repaint();
               }
           }
       }


       static class SupplierDashboard extends JFrame {
           JTextArea area;
           String supplier;

           SupplierDashboard(String supplier) {
               this.supplier = supplier;
               setTitle("SUPPLIER - " + supplier);
               setSize(700, 480);
               setLocationRelativeTo(null);
               setDefaultCloseOperation(EXIT_ON_CLOSE);
               setLayout(new BorderLayout());

               JPanel top = new JPanel();
               JButton btnLoad = new JButton("View Pending Orders");
               JButton btnSend = new JButton("Mark All Pending as Delivered");
               JButton btnLogout = new JButton("Logout");

               top.add(btnLoad);
               top.add(btnSend);
               top.add(btnLogout);

               area = new JTextArea();
               area.setEditable(false);

               add(top, BorderLayout.NORTH);
               add(new JScrollPane(area), BorderLayout.CENTER);

               btnLoad.addActionListener(e -> loadOrders());
               btnSend.addActionListener(e -> completeOrders());
               btnLogout.addActionListener(e -> {
                   this.dispose();
               });
           }

           void loadOrders() {
               area.setText("Pending Orders:\n------------------\n");
               boolean found = false;

               try (Connection c = DB.getConnection()) {
                   ResultSet rs = c.createStatement().executeQuery(
                       "SELECT order_id, product_name, quantity, ordered_by " +
                       "FROM orders WHERE status='PENDING'"
                   );

                   while (rs.next()) {
                       found = true;
                       area.append(
                           "ID: " + rs.getInt("order_id") + "  " +
                           rs.getString("product_name") + " - " +
                           rs.getInt("quantity") + " Units " +
                           "(ordered by " + rs.getString("ordered_by") + ")\n"
                       );
                   }

                   if (!found) {
                       area.append("No pending orders.\n");
                   }

               } catch (Exception ex) {
                   ex.printStackTrace();
                   area.append("Error: " + ex.getMessage());
               }
           }

           void completeOrders() {
               try (Connection c = DB.getConnection()) {

                   ResultSet check = c.createStatement().executeQuery(
                       "SELECT COUNT(*) FROM orders WHERE status='PENDING'"
                   );
                   check.next();
                   int count = check.getInt(1);

                   if (count == 0) {
                       JOptionPane.showMessageDialog(this, "No pending orders.");
                       return;
                   }

                   c.setAutoCommit(false);

                   ResultSet rs = c.createStatement().executeQuery(
                       "SELECT * FROM orders WHERE status='PENDING'"
                   );

                   while (rs.next()) {
                       String pname = rs.getString("product_name");
                       int qty = rs.getInt("quantity");

                       PreparedStatement psFind = c.prepareStatement(
                           "SELECT product_id, quantity FROM products WHERE product_name=? LIMIT 1"
                       );
                       psFind.setString(1, pname);
                       ResultSet r2 = psFind.executeQuery();

                       if (r2.next()) {
                           int pid = r2.getInt("product_id");
                           int cur = r2.getInt("quantity");

                           PreparedStatement psUp = c.prepareStatement(
                               "UPDATE products SET quantity=? WHERE product_id=?"
                           );
                           psUp.setInt(1, cur + qty);
                           psUp.setInt(2, pid);
                           psUp.executeUpdate();
                       }
                   }

                   c.createStatement().executeUpdate(
                       "UPDATE orders SET status='COMPLETED' WHERE status='PENDING'"
                   );

                   c.commit();

                   JOptionPane.showMessageDialog(this,
                           "Orders dispatched and stock updated.");
                   loadOrders();

               } catch (Exception ex) {
                   ex.printStackTrace();
                   JOptionPane.showMessageDialog(this,
                           "Error: " + ex.getMessage());
               }
           }
       }

       static class CashierDashboard extends JFrame {
           String cashier;
           DefaultTableModel cartModel;
           JLabel lblTotal;
           String customerName, customerPhone;

           CashierDashboard(String cashier) {
               this.cashier = cashier;
               setTitle("CASHIER - " + cashier);
               setSize(950,600);
               setLocationRelativeTo(null);
               setDefaultCloseOperation(EXIT_ON_CLOSE);
               setLayout(new BorderLayout(8,8));

               JPanel customerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
               customerPanel.add(new JLabel("Customer Name:"));
               JTextField txtCustomer = new JTextField(10);
               customerPanel.add(txtCustomer);
               customerPanel.add(new JLabel("Phone:"));
               JTextField txtPhone = new JTextField(10);
               customerPanel.add(txtPhone);
               JButton
               btnSetCustomer = new JButton("Set Customer");
               customerPanel.add(btnSetCustomer);
               add(customerPanel, BorderLayout.NORTH);

               JPanel productPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
               productPanel.add(new JLabel("Product:"));
               JComboBox<String> cmbProducts = new JComboBox<>();
               productPanel.add(cmbProducts);
               productPanel.add(new JLabel("Qty:"));

               JSpinner txtQtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
               productPanel.add(txtQtySpinner);
               JButton btnAdd = new JButton("Add to Cart");
               productPanel.add(btnAdd);

               cartModel = new DefaultTableModel(new String[]{"ProductID","Name","UnitPrice","Qty","LineTotal"},0);
               JTable cartTable = new JTable(cartModel);

               JPanel centerPanel = new JPanel(new BorderLayout());
               centerPanel.add(productPanel, BorderLayout.NORTH);
               centerPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
               add(centerPanel, BorderLayout.CENTER);

               JPanel south = new JPanel(new BorderLayout());
               lblTotal = new JLabel("Total: 0.00");
               JPanel btns = new JPanel();
               JButton btnGenerate = new JButton("Generate Bill");
               JButton btnCancelCart = new JButton("Cancel Cart");
               btns.add(btnGenerate);
               btns.add(btnCancelCart);
               south.add(lblTotal, BorderLayout.WEST);
               south.add(btns, BorderLayout.EAST);
               add(south, BorderLayout.SOUTH);

               productPanel.setVisible(false);

               btnSetCustomer.addActionListener(e -> {
                   String name = txtCustomer.getText().trim();
                   String phone = txtPhone.getText().trim();
                   if(name.isEmpty() || phone.isEmpty()) {
                       JOptionPane.showMessageDialog(this, "Enter customer name and phone.");
                       return;
                   }
                   customerName = name;
                   customerPhone = phone;
                   btnSetCustomer.setEnabled(false);
                   txtCustomer.setEnabled(false);
                   txtPhone.setEnabled(false);
                   productPanel.setVisible(true);

                   cmbProducts.removeAllItems();
                   try (Connection c = DB.getConnection()) {
                       ResultSet rs = c.createStatement().executeQuery("SELECT product_id, product_name FROM products");
                       while(rs.next()) {
                           cmbProducts.addItem(rs.getInt("product_id") + " - " + rs.getString("product_name"));
                       }
                   } catch(Exception ex) { ex.printStackTrace(); }
               });

               btnAdd.addActionListener(e -> {
                   String selected = (String)cmbProducts.getSelectedItem();
                   int q = ((Number) txtQtySpinner.getValue()).intValue();
                   if(selected == null || q <= 0) {
                       JOptionPane.showMessageDialog(this, "Select product and enter qty");
                       return;
                   }
                   try (Connection c = DB.getConnection()) {
                       int pid = Integer.parseInt(selected.split(" - ")[0]);
                       PreparedStatement ps = c.prepareStatement("SELECT product_name, price, quantity FROM products WHERE product_id=?");
                       ps.setInt(1, pid);
                       ResultSet rs = ps.executeQuery();
                       if(rs.next()) {
                           String name = rs.getString(1);
                           double price = rs.getDouble(2);
                           int stock = rs.getInt(3);
                           if(q > stock) {
                               JOptionPane.showMessageDialog(this,"Not enough stock. Available: "+stock);
                               return;
                           }
                           double line = q * price;
                           cartModel.addRow(new Object[]{pid,name,price,q,line});
                           recalcTotal();
                       }
                   } catch(Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
               });

               btnCancelCart.addActionListener(e -> {
                   cartModel.setRowCount(0);
                   recalcTotal();
                   customerName = null;
                   customerPhone = null;
                   txtCustomer.setEnabled(true);
                   txtPhone.setEnabled(true);
                   txtCustomer.setText("");
                   txtPhone.setText("");
                   btnSetCustomer.setEnabled(true);
                   productPanel.setVisible(false);
               });

               btnGenerate.addActionListener(e -> {
                   if(cartModel.getRowCount() == 0) {
                       JOptionPane.showMessageDialog(this,"Cart empty");
                       return;
                   }
                   double total = getCartTotal();
                   try (Connection c = DB.getConnection()) {
                       c.setAutoCommit(false);
                       PreparedStatement psSale = c.prepareStatement(
                           "INSERT INTO sales(customer_name,customer_phone,total_amount) VALUES(?,?,?)",
                           Statement.RETURN_GENERATED_KEYS
                       );
                       psSale.setString(1, customerName);
                       psSale.setString(2, customerPhone);
                       psSale.setDouble(3, total);
                       psSale.executeUpdate();
                       ResultSet gk = psSale.getGeneratedKeys();
                       int saleId = -1;
                       if(gk.next()) saleId = gk.getInt(1);
                       PreparedStatement psItem = c.prepareStatement(
                           "INSERT INTO sale_items(sale_id,product_id,quantity,price) VALUES(?,?,?,?)"
                       );
                       PreparedStatement psUp = c.prepareStatement(
                           "UPDATE products SET quantity=? WHERE product_id=?"
                       );
                       for(int i=0;i<cartModel.getRowCount();i++){
                           int pid = Integer.parseInt(cartModel.getValueAt(i,0).toString());
                           int qItem = Integer.parseInt(cartModel.getValueAt(i,3).toString());
                           double price = Double.parseDouble(cartModel.getValueAt(i,2).toString());
                           psItem.setInt(1,saleId);
                           psItem.setInt(2,pid);
                           psItem.setInt(3,qItem);
                           psItem.setDouble(4,price);
                           psItem.executeUpdate();
                           PreparedStatement cur = c.prepareStatement("SELECT quantity FROM products WHERE product_id=?");
                           cur.setInt(1,pid);
                           ResultSet r = cur.executeQuery();
                           int curQty = 0;
                           if(r.next()) curQty = r.getInt(1);
                           psUp.setInt(1,curQty - qItem);
                           psUp.setInt(2,pid);
                           psUp.executeUpdate();
                       }
                       c.commit();

                       StringBuilder bill = new StringBuilder();
                       bill.append("          SUPER MARKET BILL\n");
                       bill.append("----------------------------------------\n");
                       bill.append(String.format("Date: %s\n", java.time.LocalDate.now()));
                       bill.append(String.format("Time: %s\n", java.time.LocalTime.now().withNano(0)));
                       bill.append(String.format("Sale ID: %d\n", saleId));
                       bill.append(String.format("Customer: %s\n", customerName));
                       bill.append(String.format("Phone: %s\n", customerPhone));
                       bill.append("----------------------------------------\n");
                       bill.append(String.format("%-20s %-5s %-10s\n", "Item", "Qty", "Amount"));
                       bill.append("----------------------------------------\n");
                       for (int i = 0; i < cartModel.getRowCount(); i++) {
                           String item = cartModel.getValueAt(i, 1).toString();
                           int qty = Integer.parseInt(cartModel.getValueAt(i, 3).toString());
                           double amt = Double.parseDouble(cartModel.getValueAt(i, 4).toString());
                           if (item.length() > 20) item = item.substring(0, 20);
                           bill.append(String.format("%-20s %-5d %-10.2f\n", item, qty, amt));
                       }
                       bill.append("----------------------------------------\n");
                       bill.append(String.format("%-25s %-10.2f\n", "SUBTOTAL:", total));
                       bill.append(String.format("%-25s %-10.2f\n", "TAX (5%):", total * 0.05));
                       bill.append(String.format("%-25s %-10.2f\n", "TOTAL:", total + (total * 0.05)));
                       bill.append("----------------------------------------\n");
                       bill.append(" THANK YOU VISIT AGAIN!\n");

                       JTextArea receipt = new JTextArea(bill.toString());
                       receipt.setFont(new Font("Monospaced", Font.PLAIN, 12));
                       JScrollPane scrollPane = new JScrollPane(receipt);
                       scrollPane.setPreferredSize(new Dimension(300, 400));
                       JOptionPane.showMessageDialog(this, scrollPane, "Bill", JOptionPane.PLAIN_MESSAGE);

                       cartModel.setRowCount(0);
                       recalcTotal();
                       customerName = null;
                       customerPhone = null;
                       txtCustomer.setEnabled(true);
                       txtPhone.setEnabled(true);
                       txtCustomer.setText("");
                       txtPhone.setText("");
                       btnSetCustomer.setEnabled(true);
                       productPanel.setVisible(false);
                   } catch(Exception ex) {
                       ex.printStackTrace();
                       JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());
                   }
               });

           }

           private void recalcTotal() {
               lblTotal.setText("Total: "+String.format("%.2f", getCartTotal()));
           }

           private double getCartTotal() {
               double sum = 0;
               for(int i=0;i<cartModel.getRowCount();i++)
                   sum += Double.parseDouble(cartModel.getValueAt(i,4).toString());
               return sum;sss
           }
       }

       public static void main(String[] args) {
           System.setProperty("java.awt.headless", "false");
           EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
       }
   }