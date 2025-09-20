package com.chindea.api.apiserverpublic.hypixel_managers;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Demo/sanitized version of the original CollectionManager. In the private project,
 * it parses Hypixel API payloads to compute collection progress. Here we just
 * return a stable, human-readable map that mirrors what the controller would expect,
 * without calling external services or relying on secrets.
 */
public class CollectionManager {

    private CollectionManager() {}

    /**
     * Build a demo response for a requested collection based on the given inputs.
     *
     * @param data      Hypixel API JSON (ignored except for optional mock extraction)
     * @param profileId Selected profile id (mock)
     * @param uuid      Player UUID
     * @param collection Requested collection name (e.g., "Cobblestone")
     * @param source     Source of request (client/mod info)
     * @return Map resembling the private service's output
     */
    public static Map<String, String> getCollection(String data,
                                                    String profileId,
                                                    String uuid,
                                                    String collection,
                                                    String source) {
        Map<String, String> result = new LinkedHashMap<>();
        result.put("uuid", uuid);
        result.put("profile", profileId != null ? profileId : "demo-profile");
        result.put("collection", collection);
        result.put("source", source);
        // Demo static values to show the shape of the response
        result.put("amount", "123");
        result.put("status", "ok");
        return result;
    }
}
