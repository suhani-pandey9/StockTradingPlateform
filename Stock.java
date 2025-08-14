package org.StockTradingPlatform;

	public class Stock {
	    String symbol;
	    double price;

	    public Stock(String symbol, double price) {
	        this.symbol = symbol;
	        this.price = price;
	    }

	    public void updatePrice() {
	        double change = (Math.random() * 0.1) - 0.05;
	        price += price * change;
	        if (price < 1) price = 1;
	    }
}
