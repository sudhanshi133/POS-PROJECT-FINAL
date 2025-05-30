package com.increff.invoice.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Data class representing an item in an invoice.
 * Uses Lombok annotations for automatic getter/setter generation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceItemData {
    /**
     * Unique identifier for the item
     */
    @JsonProperty("itemId")
    private Long itemId;
    
    /**
     * Name of the product
     */
    @JsonProperty("productName")
    private String productName;
    
    /**
     * Quantity of the item ordered
     */
    private int quantity;
    
    /**
     * Price per unit of the item
     */
    @JsonProperty("sellingPrice")
    private double sellingPrice;
    
    /**
     * Total price for this item (quantity * sellingPrice)
     */
    @JsonProperty("totalPrice")
    private double totalPrice;

    /**
     * Barcode of the product
     */
    @JsonProperty("barcode")
    private String barcode;
} 