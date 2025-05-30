package com.increff.pos.helpers.util;

import com.increff.pos.helpers.exception.ApiException;
import com.increff.pos.model.form.OrderItemForm;
import com.increff.pos.model.form.*;

public class NormalizeUtil {

    private static String normalizeString(String s) {
        return (s == null) ? null : s.trim().toLowerCase();
    }

    public static void normalize(OrderItemForm form) {
        form.setBarcode(normalizeString(form.getBarcode()));
    }

    public static void normalize(ClientForm form) throws ApiException {
        String name = normalizeString(form.getClientName());
        if (name != null && !name.matches("[a-z0-9 ]+")) {
            throw new ApiException("Client name must not contain special characters.");
        }
        form.setClientName(name);
    }

    public static void normalize(InventoryForm form) {
        form.setBarcode(normalizeString(form.getBarcode()));
    }

    public static void normalize(ProductForm form) {
        form.setProductName(normalizeString(form.getProductName()));
        if (form.getUrl() != null) {
            form.setUrl(form.getUrl().trim());
        }
    }

    public static void normalize(OrderForm form) {
        if (form.getClientName() != null) {
            form.setClientName(form.getClientName().trim());
        }
        if (form.getClientPhone() != null) {
            form.setClientPhone(form.getClientPhone().trim());
        }
    }
}
