package com.stockrush.stockrush.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(int stockAvailable, int stockRequested) {
        super("Available stock: " + stockAvailable + " and requested stock: " + stockRequested);
    }
}
