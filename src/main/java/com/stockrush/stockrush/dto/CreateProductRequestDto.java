package com.stockrush.stockrush.dto;

import lombok.Data;

@Data
public class CreateProductRequestDto {

    private String productName;
    private int price;
    private int stock;
}
