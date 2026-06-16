package com.example.bandodientu.util;

import com.example.bandodientu.model.Product;

public class LangHelper {
    public static String getName(Product p, String lang) {
        if ("en".equals(lang) && p.getNameEn() != null && !p.getNameEn().trim().isEmpty()) {
            return p.getNameEn();
        }
        return p.getName();
    }

    public static String getDescription(Product p, String lang) {
        if ("en".equals(lang) && p.getDescriptionEn() != null && !p.getDescriptionEn().trim().isEmpty()) {
            return p.getDescriptionEn();
        }
        return p.getDescription();
    }
}
