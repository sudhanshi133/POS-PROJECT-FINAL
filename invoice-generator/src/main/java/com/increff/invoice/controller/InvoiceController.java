package com.increff.invoice.controller;

import com.increff.invoice.dto.InvoiceDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pos/api/order/invoice")
public class InvoiceController {

    @Autowired
    private InvoiceDto invoiceDto;

    @RequestMapping(value = "/{orderId}", method = RequestMethod.GET)
    @ResponseBody
    public ResponseEntity<?> generateInvoice(@PathVariable Long orderId) {
        return invoiceDto.generateInvoice(orderId);
    }
} 