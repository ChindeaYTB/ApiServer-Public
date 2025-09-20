package com.chindea.api.apiserverpublic.hypixel_managers;

/**
 * Demo/sanitized version of the original ProfileManager used to select a player's active profile
 * from Hypixel API data. In this public demo, no real API calls or parsing of external data occurs.
 * Instead, we return a stable mock profile id so the controllers and services can demonstrate
 * their interaction patterns.
 */
public class ProfileManager {

    private ProfileManager() {}

    /**
     * In the real project, this would inspect the Hypixel API payload and determine the selected profile id.
     * For the demo, we simply return a constant mock profile id.
     *
     * @param data JSON string payload (ignored in demo)
     * @return mock profile id
     */
    public static String findSelectedProfileId(String data) {
        // Optionally, try to extract a profile_id if present in the provided demo JSON.
        if (data != null) {
            int idx = data.indexOf("\"profile_id\"");
            if (idx >= 0) {
                int colon = data.indexOf(':', idx);
                int firstQuote = data.indexOf('"', colon + 1);
                int secondQuote = data.indexOf('"', firstQuote + 1);
                if (firstQuote > 0 && secondQuote > firstQuote) {
                    return data.substring(firstQuote + 1, secondQuote);
                }
            }
        }
        return "demo-profile";
    }
}
