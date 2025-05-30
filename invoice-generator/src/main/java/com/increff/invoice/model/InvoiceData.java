package com.increff.invoice.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceData {
    private Long orderId;
    
    @JsonProperty("name")
    private String clientName;
    
    @JsonProperty("phoneNumber")
    private String clientPhone;
    
    @JsonProperty("orderItems")
    private List<InvoiceItemData> orderItems = new ArrayList<>();
    
    private double totalPrice;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.S")
    @JsonProperty("orderTime")
    private LocalDateTime orderTime;
} 


// java -jar target/invoice-generator-1.0-SNAPSHOT-jar-with-dependencies.jar