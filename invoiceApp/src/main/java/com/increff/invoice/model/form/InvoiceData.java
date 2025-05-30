package com.increff.invoice.model.form;

import com.increff.invoice.pojo.InvoicePojo;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvoiceData {
    private int id;
    private int orderId;
    private String base64pdf;

    public InvoiceData() {
    }

    public InvoiceData(int id, int orderId, String base64pdf) {
        this.id = id;
        this.orderId = orderId;
        this.base64pdf = base64pdf;
    }

    public InvoiceData(InvoicePojo pojo) {
        this.id = pojo.getId();
        this.orderId = pojo.getOrderId();
        this.base64pdf = pojo.getBase64pdf();
    }
}