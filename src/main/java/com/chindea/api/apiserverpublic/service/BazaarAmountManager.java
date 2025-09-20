package com.chindea.api.apiserverpublic.service;

import org.springframework.stereotype.Component;

@Component
public class BazaarAmountManager {
    public static int getEnchantedAmount(String collection) {
        // Demo recipe amounts
        if (collection == null) return 0;
        return switch (collection.toLowerCase()) {
            case "cobblestone" -> 160; // e.g., 160 cobblestone for enchanted
            default -> 0;
        };
    }

    public static int getSuperAmount(String collection) {
        if (collection == null) return 0;
        return switch (collection.toLowerCase()) {
            case "cobblestone" -> 32000; // demo super compacted amount
            default -> 0;
        };
    }
}
