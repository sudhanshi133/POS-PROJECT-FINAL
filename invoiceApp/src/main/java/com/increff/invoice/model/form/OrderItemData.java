package com.increff.invoice.model.form;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemData {
    private Integer itemId;
    private String productName;
    private Integer quantity;
    private Double sellingPrice;
    private Double totalPrice;
    private String barcode;
} 