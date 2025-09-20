package com.chindea.api.apiserverpublic.bazaarprices;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Demo/sanitized version of the original HypixelBazaarFetcher.
 * In the private project, this component fetches live bazaar prices from
 * external APIs and updates internal price caches. In this public demo,
 * no external calls are made and no secrets are required.
 * <p>
 * Instead, we provide a static/deterministic map of bazaar prices so that
 * the rest of the system can demonstrate how it would consume such data.
 */
public final class HypixelBazaarFetcher {

    private HypixelBazaarFetcher() {}

    /**
     * Returns a deterministic set of demo bazaar prices.
     * Keys mirror the naming used by the original codebase.
     */
    public static Map<String, Float> fetchLatestBazaarPrices() {
        Map<String, Float> prices = new LinkedHashMap<>();
        // Demo values chosen to be sensible, stable, and non-sensitive
        prices.put("COBBLESTONE", 3.0f);
        prices.put("OAK_WOOD", 2.5f);
        prices.put("ENCHANTED_COBBLESTONE", 512.5f);
        prices.put("SUPER_COMPACTED_COBBLESTONE", 12000.0f);
        prices.put("GEMSTONE_RUBY", 42.0f);
        prices.put("GEMSTONE_SAPPHIRE", 41.0f);
        return prices;
    }
}
