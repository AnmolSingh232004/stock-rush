package com.stockrush.stockrush.exception;

public class OrderInProgress extends RuntimeException {
    public OrderInProgress() {
        super("Request in progress");
    }
}
