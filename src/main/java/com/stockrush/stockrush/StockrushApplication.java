package com.stockrush.stockrush;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
public class StockrushApplication {

	public static void main(String[] args) {
		SpringApplication.run(StockrushApplication.class, args);
	}

}
