package com.chindea.api.apiserverpublic.service;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class BazaarNameManager {

    public static String matchNormalType(String collection) {
        if (collection == null) return null;
        return switch (collection.toLowerCase()) {
            case "cobblestone" -> "COBBLESTONE";
            case "oak" -> "OAK_WOOD";
            default -> null;
        };
    }

    public static String matchEnchantedType(String collection) {
        if (collection == null) return null;
        return switch (collection.toLowerCase()) {
            case "cobblestone" -> "ENCHANTED_COBBLESTONE";
            default -> null;
        };
    }

    public static String matchSuperEnchantedType(String collection) {
        if (collection == null) return null;
        return switch (collection.toLowerCase()) {
            case "cobblestone" -> "SUPER_COMPACTED_COBBLESTONE";
            default -> null;
        };
    }

    public static List<String> matchGemstoneType(String collection) {
        if (collection == null) return null;
        if (collection.equalsIgnoreCase("gemstone")) {
            return Arrays.asList("GEMSTONE_RUBY", "GEMSTONE_SAPPHIRE");
        }
        return null;
    }
}
