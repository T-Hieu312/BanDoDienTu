package com.example.bandodientu.util;

import com.example.bandodientu.model.Product;

public class ProductPriceUtil {
    
    public static class PriceInfo {
        public boolean isDiscounted;
        public int discountPercent;
        public double oldPrice;
        public double currentPrice;
        public String formattedCurrentPrice;
        public String formattedOldPrice;
    }

    public static PriceInfo getPriceInfo(Product product) {
        PriceInfo info = new PriceInfo();
        if (product == null) return info;

        int basePrice = product.getPrice();
        int discount = product.getDiscount();

        if (discount > 0) {
            info.isDiscounted = true;
            info.discountPercent = discount;
            info.oldPrice = basePrice;
            info.currentPrice = basePrice * (1 - (discount / 100.0));
            info.formattedOldPrice = String.format("%,d₫", basePrice);
            info.formattedCurrentPrice = String.format("%,.0f₫", info.currentPrice);
        } else {
            info.isDiscounted = false;
            info.discountPercent = 0;
            info.currentPrice = basePrice;
            info.formattedCurrentPrice = String.format("%,d₫", basePrice);
        }
        
        return info;
    }

    // Lấy giá cuối cùng (đã giảm) để tính toán
    public static double getFinalPrice(Product product) {
        if (product == null) return 0;
        if (product.getDiscount() > 0) {
            return product.getPrice() * (1 - (product.getDiscount() / 100.0));
        }
        return product.getPrice();
    }
}
