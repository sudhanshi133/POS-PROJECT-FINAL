package com.increff.invoice.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DailyReportData {
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    private int orderCount;
    private int itemCount;
    private double revenue;
    private int totalItems;
} 