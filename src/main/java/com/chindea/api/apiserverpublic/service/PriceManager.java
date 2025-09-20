package com.chindea.api.apiserverpublic.service;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
public class PriceManager {
    private static final Map<String, Integer> PRICE_MAPPING = new HashMap<>();
    private static final Map<String, Float> PRICE_MAPPING_BAZAAR = new HashMap<>();

    static {
        // Demo static prices
        PRICE_MAPPING.put("cobblestone", 3);
        PRICE_MAPPING.put("oak", 2);

        PRICE_MAPPING_BAZAAR.put("ENCHANTED_COBBLESTONE", 512.5f);
        PRICE_MAPPING_BAZAAR.put("SUPER_COMPACTED_COBBLESTONE", 12000.0f);
        PRICE_MAPPING_BAZAAR.put("GEMSTONE_RUBY", 42.0f);
        PRICE_MAPPING_BAZAAR.put("GEMSTONE_SAPPHIRE", 41.0f);
    }

    public static Map<String, Integer> getPriceMapping() {
        return Collections.unmodifiableMap(PRICE_MAPPING);
    }

    public static Map<String, Float> getPriceMappingBazaar() {
        return Collections.unmodifiableMap(PRICE_MAPPING_BAZAAR);
    }
}
