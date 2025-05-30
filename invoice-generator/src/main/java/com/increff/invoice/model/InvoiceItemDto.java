package com.increff.invoice.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceItemDto {
    @JsonProperty("productName")
    private String productName;
    
    private int quantity;
    @JsonProperty("sellingPrice")
    private double sellingPrice;
    @JsonProperty("totalPrice")
    private double totalPrice;
} 