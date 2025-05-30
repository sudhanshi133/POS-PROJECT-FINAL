package com.increff.invoice.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDto {
    private Long orderId;
     @JsonProperty("name")
    private String clientName;
    @JsonProperty("phoneNumber")
    private String clientPhone;
    @JsonProperty("orderItems")
    private List<InvoiceItemDto> orderItems = new ArrayList<>();
     private double totalPrice;
} 


// java -jar target/invoice-generator-1.0-SNAPSHOT-jar-with-dependencies.jar