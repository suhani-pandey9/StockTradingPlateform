package org.StockTradingPlatform;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;

public class StockTradingPlatform extends JFrame {
    private Map<String, Stock> market;
    private User user;
    private DefaultTableModel marketTableModel, portfolioTableModel;
    private JLabel balanceLabel, portfolioValueLabel;
    private DecimalFormat df = new DecimalFormat("#.##");

    public StockTradingPlatform() {
        setTitle("Stock Trading Platform");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        user = loadUserData();
        if (user == null) user = new User(10000.00);

        market = new LinkedHashMap<>();
        market.put("AAPL", new Stock("AAPL", 150.00));
        market.put("GOOG", new Stock("GOOG", 2800.00));
        market.put("TSLA", new Stock("TSLA", 700.00));
        market.put("AMZN", new Stock("AMZN", 3400.00));
        market.put("MSFT", new Stock("MSFT", 300.00));

        JPanel topPanel = new JPanel(new GridLayout(1, 2));
        balanceLabel = new JLabel();
        portfolioValueLabel = new JLabel();
        updateBalanceLabels();
        topPanel.add(balanceLabel);
        topPanel.add(portfolioValueLabel);

        marketTableModel = new DefaultTableModel(new Object[]{"Stock", "Price"}, 0);
        JTable marketTable = new JTable(marketTableModel);
        JScrollPane marketScroll = new JScrollPane(marketTable);

        portfolioTableModel = new DefaultTableModel(new Object[]{"Stock", "Quantity", "Value"}, 0);
        JTable portfolioTable = new JTable(portfolioTableModel);
        JScrollPane portfolioScroll = new JScrollPane(portfolioTable);

        JPanel buttonPanel = new JPanel();
        JButton buyButton = new JButton("Buy");
        JButton sellButton = new JButton("Sell");
        buttonPanel.add(buyButton);
        buttonPanel.add(sellButton);

        buyButton.addActionListener(e -> tradeStock("BUY", marketTable));
        sellButton.addActionListener(e -> tradeStock("SELL", marketTable));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, marketScroll, portfolioScroll);
        splitPane.setDividerLocation(400);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        Timer timer = new Timer(2000, e -> updateMarketPrices());
        timer.start();

        updateMarketTable();
        updatePortfolioTable();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveUserData();
            }
        });
    }

    private void updateBalanceLabels() {
        balanceLabel.setText("Balance: $" + df.format(user.balance));
        portfolioValueLabel.setText("Portfolio Value: $" + df.format(user.getPortfolioValue(market)));
    }

    private void updateMarketPrices() {
        for (Stock stock : market.values()) {
            stock.updatePrice();
        }
        updateMarketTable();
        updatePortfolioTable();
        updateBalanceLabels();
    }

    private void updateMarketTable() {
        marketTableModel.setRowCount(0);
        for (Stock stock : market.values()) {
            marketTableModel.addRow(new Object[]{stock.symbol, "$" + df.format(stock.price)});
        }
    }

    private void updatePortfolioTable() {
        portfolioTableModel.setRowCount(0);
        for (String sym : user.portfolio.keySet()) {
            int qty = user.portfolio.get(sym);
            double val = qty * market.get(sym).price;
            portfolioTableModel.addRow(new Object[]{sym, qty, "$" + df.format(val)});
        }
    }

    private void tradeStock(String type, JTable marketTable) {
        int selectedRow = marketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a stock first!");
            return;
        }
        String symbol = (String) marketTableModel.getValueAt(selectedRow, 0);
        Stock stock = market.get(symbol);

        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (qtyStr == null) return;
        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) throw new NumberFormatException();

            if (type.equals("BUY")) {
                if (stock.price * qty > user.balance) {
                    JOptionPane.showMessageDialog(this, "Not enough balance!");
                    return;
                }
                user.buyStock(stock, qty);
            } else {
                if (!user.portfolio.containsKey(symbol) || user.portfolio.get(symbol) < qty) {
                    JOptionPane.showMessageDialog(this, "Not enough stocks to sell!");
                    return;
                }
                user.sellStock(stock, qty);
            }

            updatePortfolioTable();
            updateBalanceLabels();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity!");
        }
    }

    private void saveUserData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("portfolio.dat"))) {
            oos.writeObject(user);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private User loadUserData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("portfolio.dat"))) {
            return (User) ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StockTradingPlatform app = new StockTradingPlatform();
            app.setVisible(true);
        });
    }
}
