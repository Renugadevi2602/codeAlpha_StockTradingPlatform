import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class StockTradingPlatform extends JFrame {

    static final String FILE_NAME = "stock_users.dat";

    static final Color BG = new Color(16, 24, 39);
    static final Color CARD = new Color(32, 47, 70);
    static final Color BLUE = new Color(36, 120, 229);
    static final Color WHITE = Color.WHITE;
    static final Color TEXT = new Color(183, 201, 226);
    static final Color RED = new Color(217, 75, 89);
    static final Color GREEN = new Color(35, 170, 120);

    static class Stock {
        String symbol, name;
        double price;

        Stock(String symbol, String name, double price) {
            this.symbol = symbol;
            this.name = name;
            this.price = price;
        }
    }

    static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        String name;
        double balance;

        User(String name, double balance) {
            this.name = name;
            this.balance = balance;
        }
    }

    static class Holding implements Serializable {
        private static final long serialVersionUID = 1L;
        int quantity;
        double averagePrice;
    }

    static class Transaction implements Serializable {
        private static final long serialVersionUID = 1L;
        String type, symbol;
        int quantity;
        double price;

        Transaction(String type, String symbol,
                    int quantity, double price) {
            this.type = type;
            this.symbol = symbol;
            this.quantity = quantity;
            this.price = price;
        }
    }

    static class Account implements Serializable {
        private static final long serialVersionUID = 1L;

        User user;
        Map<String, Holding> portfolio = new LinkedHashMap<>();
        java.util.List<Transaction> transactions = new ArrayList<>();

        Account(String name, double balance) {
            user = new User(name, balance);
        }
    }

    Map<String, Account> accounts = new LinkedHashMap<>();
    Map<String, Stock> stocks = new LinkedHashMap<>();

    Account currentAccount;

    JLabel balanceLabel, investedLabel, valueLabel, profitLabel;
    JTable marketTable, portfolioTable, transactionTable;
    JTextField quantityField;

    public StockTradingPlatform() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);

        initializeStocks();
        loadData();
        showLoginScreen();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveData();
            }
        });
    }

    void initializeStocks() {
        stocks.put("TCS", new Stock("TCS",
                "Tata Consultancy Services", 3500));
        stocks.put("INFY", new Stock("INFY",
                "Infosys", 1800));
        stocks.put("RELIANCE", new Stock("RELIANCE",
                "Reliance Industries", 2900));
        stocks.put("HDFC", new Stock("HDFC",
                "HDFC Bank", 1650));
        stocks.put("WIPRO", new Stock("WIPRO",
                "Wipro", 550));
        stocks.put("ITC", new Stock("ITC",
                "ITC Limited", 450));
    }

    void saveData() {
        try (ObjectOutputStream out =
                new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {
            out.writeObject(accounts);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to save data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    void loadData() {
        File file = new File(FILE_NAME);

        if (!file.exists()) return;

        try (ObjectInputStream in =
                new ObjectInputStream(
                new FileInputStream(file))) {
            accounts = (Map<String, Account>) in.readObject();
        } catch (IOException | ClassNotFoundException |
                 ClassCastException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load saved accounts.");
            accounts = new LinkedHashMap<>();
        }
    }
    void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(
                12, 20, 12, 20));
    }

    void styleTable(JTable table) {
        table.setBackground(CARD);
        table.setForeground(WHITE);
        table.setGridColor(new Color(65, 82, 105));
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setSelectionBackground(BLUE);
        table.setSelectionForeground(WHITE);

        table.getTableHeader().setBackground(BLUE);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));
    }

    void showLoginScreen() {
        setTitle("Stock Trading Platform - Login");

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel(
                "STOCK TRADING PLATFORM",
                SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(WHITE);

        JTextField nameField = new JTextField(18);
        JTextField balanceField = new JTextField("100000", 18);

        JButton loginButton = new JButton("EXISTING USER LOGIN");
        JButton registerButton = new JButton("NEW USER REGISTER");

        styleButton(loginButton, BLUE);
        styleButton(registerButton, GREEN);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;

        JLabel nameLabel = new JLabel("User Name:");
        nameLabel.setForeground(WHITE);
        panel.add(nameLabel, gbc);

        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;

        JLabel balanceTitle = new JLabel("Starting Balance:");
        balanceTitle.setForeground(WHITE);
        panel.add(balanceTitle, gbc);

        gbc.gridx = 1;
        panel.add(balanceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        gbc.gridy = 4;
        panel.add(registerButton, gbc);

        loginButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String key = name.toLowerCase(Locale.ROOT);

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Enter username.");
                return;
            }

            if (!accounts.containsKey(key)) {
                JOptionPane.showMessageDialog(this,
                        "Account not found. Register first.");
                return;
            }

            currentAccount = accounts.get(key);
            createDashboard();
        });

        registerButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String key = name.toLowerCase(Locale.ROOT);

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Enter username.");
                return;
            }

            if (accounts.containsKey(key)) {
                JOptionPane.showMessageDialog(this,
                        "Username already exists.");
                return;
            }

            try {
                double amount = Double.parseDouble(
                        balanceField.getText().trim());

                if (!Double.isFinite(amount) || amount <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Enter valid balance.");
                    return;
                }

                currentAccount = new Account(name, amount);
                accounts.put(key, currentAccount);

                saveData();
                createDashboard();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Enter valid balance.");
            }
        });

        setContentPane(panel);
        setVisible(true);
    }

    void createDashboard() {
        getContentPane().removeAll();

        setTitle("Stock Trading Platform - "
                + currentAccount.user.name);

        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BG);

        JLabel heading = new JLabel(
                "Welcome, " + currentAccount.user.name
                + " | STOCK TRADING DASHBOARD",
                SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 21));
        heading.setForeground(WHITE);

        JButton logoutButton = new JButton("LOGOUT");
        styleButton(logoutButton, RED);

        logoutButton.addActionListener(e -> {
            saveData();
            currentAccount = null;
            showLoginScreen();
        });

        top.add(heading, BorderLayout.CENTER);
        top.add(logoutButton, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(BG);

        JPanel summary = new JPanel(
                new GridLayout(1, 4, 10, 10));
        summary.setBackground(BG);

        balanceLabel = new JLabel();
        investedLabel = new JLabel();
        valueLabel = new JLabel();
        profitLabel = new JLabel();

        summary.add(createCard("Available Balance", balanceLabel));
        summary.add(createCard("Invested Amount", investedLabel));
        summary.add(createCard("Portfolio Value", valueLabel));
        summary.add(createCard("Profit / Loss", profitLabel));

        center.add(summary, BorderLayout.NORTH);

        JPanel tables = new JPanel(
                new GridLayout(1, 3, 10, 10));
        tables.setBackground(BG);

        marketTable = new JTable(new DefaultTableModel(
                new Object[]{"Symbol", "Stock Name", "Price"}, 0));

        portfolioTable = new JTable(new DefaultTableModel(
                new Object[]{"Symbol", "Quantity", "Average Price"}, 0));

        transactionTable = new JTable(new DefaultTableModel(
                new Object[]{"Type", "Symbol", "Quantity", "Price"}, 0));

        styleTable(marketTable);
        styleTable(portfolioTable);
        styleTable(transactionTable);

        tables.add(createTablePanel("Market Data", marketTable));
        tables.add(createTablePanel("My Portfolio", portfolioTable));
        tables.add(createTablePanel(
                "Transaction History", transactionTable));

        center.add(tables, BorderLayout.CENTER);

        JPanel tradePanel = new JPanel(new FlowLayout());
        tradePanel.setBackground(BG);

        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setForeground(WHITE);

        quantityField = new JTextField(8);

        JButton buyButton = new JButton("BUY STOCK");
        JButton sellButton = new JButton("SELL STOCK");
        JButton refreshButton = new JButton("REFRESH");
        JButton updatePriceButton = new JButton("UPDATE PRICE");

        styleButton(buyButton, BLUE);
        styleButton(sellButton, RED);
        styleButton(refreshButton, CARD);
        styleButton(updatePriceButton, GREEN);

        tradePanel.add(quantityLabel);
        tradePanel.add(quantityField);
        tradePanel.add(buyButton);
        tradePanel.add(sellButton);
        tradePanel.add(refreshButton);
        tradePanel.add(updatePriceButton);

        center.add(tradePanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        buyButton.addActionListener(e -> trade("BUY"));
        sellButton.addActionListener(e -> trade("SELL"));
        refreshButton.addActionListener(e -> updateDashboard());
        updatePriceButton.addActionListener(e -> updateStockPrice());

        updateDashboard();

        setSize(1200, 750);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
        setVisible(true);
    }
    JPanel createCard(String title, JLabel value) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLUE),
                BorderFactory.createEmptyBorder(12, 8, 12, 8)));

        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setForeground(TEXT);
        heading.setFont(new Font("Arial", Font.BOLD, 13));

        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setForeground(WHITE);
        value.setFont(new Font("Arial", Font.BOLD, 18));

        card.add(heading);
        card.add(value);
        return card;
    }

    JPanel createTablePanel(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BLUE),
                title, 0, 0,
                new Font("Arial", Font.BOLD, 13), WHITE));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // UPDATE STOCK PRICE
    void updateStockPrice() {
        int row = marketTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a stock first.");
            return;
        }

        String symbol = marketTable.getValueAt(row, 0).toString();
        Stock stock = stocks.get(symbol);

        String input = JOptionPane.showInputDialog(this,
                "Enter new price for " + symbol, stock.price);

        if (input == null) return;

        try {
            double newPrice = Double.parseDouble(input.trim());

            if (!Double.isFinite(newPrice) || newPrice <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Enter valid price.");
                return;
            }

            stock.price = newPrice;
            updateDashboard();

            JOptionPane.showMessageDialog(this,
                    "Stock price updated!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid number.");
        }
    }

    // BUY AND SELL
    void trade(String type) {
        int row = marketTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a stock first.");
            return;
        }

        try {
            int quantity = Integer.parseInt(
                    quantityField.getText().trim());

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Quantity must be greater than zero.");
                return;
            }

            String symbol = marketTable.getValueAt(row, 0).toString();
            Stock stock = stocks.get(symbol);
            double total = stock.price * quantity;

            User user = currentAccount.user;
            Map<String, Holding> portfolio =
                    currentAccount.portfolio;

            if (type.equals("BUY")) {

                if (total > user.balance) {
                    JOptionPane.showMessageDialog(this,
                            "Insufficient balance!");
                    return;
                }

                Holding holding = portfolio.get(symbol);

                if (holding == null) {
                    holding = new Holding();
                    portfolio.put(symbol, holding);
                }

                double oldCost =
                        holding.averagePrice * holding.quantity;

                holding.quantity += quantity;

                holding.averagePrice =
                        (oldCost + total) / holding.quantity;

                user.balance -= total;

            } else {

                Holding holding = portfolio.get(symbol);

                if (holding == null ||
                        holding.quantity < quantity) {
                    JOptionPane.showMessageDialog(this,
                            "Not enough shares!");
                    return;
                }

                holding.quantity -= quantity;
                user.balance += total;

                if (holding.quantity == 0) {
                    portfolio.remove(symbol);
                }
            }

            currentAccount.transactions.add(
                    new Transaction(type, symbol,
                            quantity, stock.price));

            quantityField.setText("");
            updateDashboard();
            saveData();

            JOptionPane.showMessageDialog(this,
                    type + " successful!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid quantity.");
        }
    }

    // UPDATE DASHBOARD AND PROFIT / LOSS
    void updateDashboard() {
        User user = currentAccount.user;

        balanceLabel.setText(
                String.format("Rs. %.2f", user.balance));

        DefaultTableModel marketModel =
                (DefaultTableModel) marketTable.getModel();

        marketModel.setRowCount(0);

        for (Stock stock : stocks.values()) {
            marketModel.addRow(new Object[]{
                    stock.symbol, stock.name, stock.price});
        }

        DefaultTableModel portfolioModel =
                (DefaultTableModel) portfolioTable.getModel();

        portfolioModel.setRowCount(0);

        double invested = 0;
        double currentValue = 0;

        for (Map.Entry<String, Holding> entry :
                currentAccount.portfolio.entrySet()) {

            String symbol = entry.getKey();
            Holding holding = entry.getValue();
            Stock stock = stocks.get(symbol);

            invested += holding.averagePrice * holding.quantity;
            currentValue += stock.price * holding.quantity;

            portfolioModel.addRow(new Object[]{
                    symbol,
                    holding.quantity,
                    String.format("%.2f", holding.averagePrice)
            });
        }

        investedLabel.setText(
                String.format("Rs. %.2f", invested));

        valueLabel.setText(
                String.format("Rs. %.2f", currentValue));

        double profit = currentValue - invested;

        profitLabel.setText(
                String.format("Rs. %.2f", profit));

        profitLabel.setForeground(
                profit >= 0 ? GREEN : RED);

        DefaultTableModel transactionModel =
                (DefaultTableModel) transactionTable.getModel();

        transactionModel.setRowCount(0);

        for (Transaction t : currentAccount.transactions) {
            transactionModel.addRow(new Object[]{
                    t.type, t.symbol, t.quantity, t.price});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StockTradingPlatform::new);
    }
}