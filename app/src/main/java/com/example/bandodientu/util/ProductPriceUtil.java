package com.example.bandodientu.util;

import java.util.Random;

public class ProductPriceUtil {
    
    public static class PriceInfo {
        public boolean isDiscounted;
        public int discountPercent;
        public double oldPrice;
        public String formattedCurrentPrice;
        public String formattedOldPrice;
    }

    public static PriceInfo getPriceInfo(int productId, int currentPrice) {
        PriceInfo info = new PriceInfo();
        
        // Use product ID as seed to ensure consistency everywhere
        Random random = new Random(productId);
        info.isDiscounted = random.nextBoolean();
        
        info.formattedCurrentPrice = String.format("%,d₫", currentPrice);

        if (info.isDiscounted) {
            info.discountPercent = 10 + random.nextInt(41); // 10% - 50%
            info.oldPrice = currentPrice * (1 + (info.discountPercent / 100.0));
            info.formattedOldPrice = String.format("%,.0f₫", info.oldPrice);
        }
        
        return info;
    }
}
