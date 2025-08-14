package org.StockTradingPlatform;

	import java.io.Serializable;
	import java.util.HashMap;
	import java.util.Map;

	public class User implements Serializable {
	    double balance;
	    Map<String, Integer> portfolio;

	    public User(double startingBalance) {
	        this.balance = startingBalance;
	        this.portfolio = new HashMap<>();
	    }

	    public void buyStock(Stock stock, int quantity) {
	        double cost = stock.price * quantity;
	        if (cost <= balance) {
	            balance -= cost;
	            portfolio.put(stock.symbol, portfolio.getOrDefault(stock.symbol, 0) + quantity);
	        }
	    }

	    public void sellStock(Stock stock, int quantity) {
	        int owned = portfolio.getOrDefault(stock.symbol, 0);
	        if (quantity <= owned) {
	            balance += stock.price * quantity;
	            if (quantity == owned) {
	                portfolio.remove(stock.symbol);
	            } else {
	                portfolio.put(stock.symbol, owned - quantity);
	            }
	        }
	    }

	    public double getPortfolioValue(Map<String, Stock> market) {
	        double total = 0;
	        for (String sym : portfolio.keySet()) {
	            total += portfolio.get(sym) * market.get(sym).price;
	        }
	        return total;
	    }
}
