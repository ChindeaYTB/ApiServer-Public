package com.chindea.api.apiserverpublic.service;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CollectionNameManager {

    private static final Map<String, List<String>> COLLECTIONS = new LinkedHashMap<>();
    private static final Map<String, String> HYPIXEL_COLLECTIONS = new HashMap<>();

    static {
        COLLECTIONS.put("Mining", new ArrayList<>(Arrays.asList("Cobblestone")));
        COLLECTIONS.put("Foraging", new ArrayList<>(Arrays.asList("Oak")));

        HYPIXEL_COLLECTIONS.put("Cobblestone", "COBBLESTONE");
        HYPIXEL_COLLECTIONS.put("Oak", "LOG");
    }

    public static Map<String, List<String>> getCollections() {
        return Collections.unmodifiableMap(COLLECTIONS);
    }

    // Admin operations (demo-only; not persisted)
    public boolean addCollection(String category, String collection) {
        List<String> list = COLLECTIONS.computeIfAbsent(category, c -> new ArrayList<>());
        if (list.contains(collection)) return false;
        list.add(collection);
        return true;
    }

    public boolean removeCollection(String category, String collection) {
        List<String> list = COLLECTIONS.get(category);
        if (list == null) return false;
        return list.remove(collection);
    }

    public boolean addHypixelCollection(String collectionName, String hypixelCollection) {
        if (HYPIXEL_COLLECTIONS.containsKey(collectionName)) return false;
        HYPIXEL_COLLECTIONS.put(collectionName, hypixelCollection);
        return true;
    }

    public boolean removeHypixelCollection(String collectionName) {
        return HYPIXEL_COLLECTIONS.remove(collectionName) != null;
    }

    public boolean updateHypixelCollection(String collectionName, String hypixelCollection) {
        if (!HYPIXEL_COLLECTIONS.containsKey(collectionName)) return false;
        HYPIXEL_COLLECTIONS.put(collectionName, hypixelCollection);
        return true;
    }
}
