package com.chindea.api.apiserverpublic.controllers;

import com.chindea.api.apiserverpublic.limiter.ApiRateLimiter;
import com.chindea.api.apiserverpublic.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/v2")
public class ApiControllerV2 {

    private final TokenService tokenService;
    private final ApiRateLimiter apiRateLimiter;

    public ApiControllerV2(TokenService tokenService, ApiRateLimiter apiRateLimiter) {
        this.tokenService = tokenService;
        this.apiRateLimiter = apiRateLimiter;
    }

    @GetMapping("/get-token")
    public ResponseEntity<Map<String, Object>> getToken(@RequestHeader("X-UUID") String uuid) {
        if (apiRateLimiter.tryConsumeGetToken()) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Global rate limit exceeded. Try again later."));
        }
        if (apiRateLimiter.tryConsumePlayer(uuid)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Rate limit per player exceeded. Try again later."));
        }

        // Demo: generate a mock token without real JWT signing
        Optional<com.chindea.api.apiserverpublic.domain.Token> existingTokenOptional = tokenService.findByUUID(uuid).getBody();
        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(86400);
        String token;
        if (existingTokenOptional != null && existingTokenOptional.isPresent() && now.isBefore(existingTokenOptional.get().getExpiration())) {
            token = existingTokenOptional.get().getToken();
        } else {
            token = "mock-token-" + UUID.randomUUID();
            com.chindea.api.apiserverpublic.domain.Token t = existingTokenOptional.orElseGet(com.chindea.api.apiserverpublic.domain.Token::new);
            t.setUUID(uuid);
            t.setToken(token);
            t.setExpiration(expiration);
            tokenService.save(t);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    // Gives the mod all available collections
    @GetMapping("/get-collections")
    public ResponseEntity<?> getCollections(@RequestHeader("X-GAME-VERSION") String gameVersion) {
        Map<String, List<String>> collections = getCollections();
        if ("1.8.9".equals(gameVersion)) {
            List<String> foraging = collections.get("Foraging");
            if (foraging != null) {
                foraging.removeIf(item -> !item.equalsIgnoreCase("oak"));
            }
        }
        return ResponseEntity.ok(collections);
    }

    private Map<String, List<String>> getCollections() {
        Map<String, List<String>> copy = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : CollectionNameManager.getCollections().entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return copy;
    }

    @GetMapping("/hypixelapi")
    public ResponseEntity<?> getHypixelApiData(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader("X-UUID") String uuid,
            @RequestHeader("X-COLLECTION") String collection,
            @RequestHeader("X-SOURCE") String source
    ) {
        if (apiRateLimiter.tryConsumeCollection()) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Rate limit exceeded. Try again later."));
        }
        if (!authorizationHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Authorization header format.");
        }
        if (collection == null || collection.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Collection header is required.");
        }
        if (source == null || source.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Source header is required.");
        }

        // Demo: integrate sanitized hypixel_managers to mirror the original structure
        String data = tokenService.fetchDataFromHypixelApi(uuid);
        String profile = com.chindea.api.apiserverpublic.hypixel_managers.ProfileManager.findSelectedProfileId(data);
        Map<String, String> collectionData = com.chindea.api.apiserverpublic.hypixel_managers.CollectionManager.getCollection(
                data, profile, uuid, collection, source
        );
        return ResponseEntity.ok(collectionData);
    }

    @GetMapping("/npc-prices")
    public ResponseEntity<Map<String, Integer>> getPrices() {
        Map<String, Integer> prices = new HashMap<>(PriceManager.getPriceMapping());
        return ResponseEntity.ok(prices);
    }

    @GetMapping("/bazaar-prices")
    public ResponseEntity<?> getBazaarPrices(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestHeader("X-UUID") String uuid,
            @RequestHeader("X-COLLECTION") String collection,
            @RequestHeader("X-TYPE") String type
    ) {
        if (apiRateLimiter.tryConsumeBazaar()) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Rate limit exceeded. Try again later."));
        }
        if (!authorizationHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Authorization header format.");
        }
        if (collection == null || collection.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Collection header is required.");
        }
        if (type == null || type.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Type header is required.");
        }

        Map<String, Object> response = new LinkedHashMap<>();
        switch (type) {
            case "normal" -> {
                String bazaarName = BazaarNameManager.matchNormalType(collection);
                if (bazaarName == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No item found for the given collection.");
                }
                Float price = PriceManager.getPriceMappingBazaar().get(bazaarName);
                response.put(bazaarName, price);
                return ResponseEntity.ok(response);
            }
            case "enchanted" -> {
                String enchantedItem = BazaarNameManager.matchEnchantedType(collection);
                String superEnchantedItem = BazaarNameManager.matchSuperEnchantedType(collection);
                Map<String, Float> prices = new LinkedHashMap<>();
                Map<String, Integer> recipe = new LinkedHashMap<>();
                if (enchantedItem == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No enchanted counterparts found for this collection.");
                }
                prices.put(enchantedItem, PriceManager.getPriceMappingBazaar().get(enchantedItem));
                recipe.put(enchantedItem, BazaarAmountManager.getEnchantedAmount(collection));
                if (superEnchantedItem != null) {
                    prices.put(superEnchantedItem, PriceManager.getPriceMappingBazaar().get(superEnchantedItem));
                    recipe.put(superEnchantedItem, BazaarAmountManager.getSuperAmount(collection));
                }
                response.put("prices", prices);
                response.put("recipe", recipe);
                return ResponseEntity.ok(response);
            }
            case "gemstone" -> {
                List<String> gemstone_variants = BazaarNameManager.matchGemstoneType(collection);
                if (gemstone_variants == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No gemstone found for the given collection.");
                }
                for (String variant : gemstone_variants) {
                    Float price = PriceManager.getPriceMappingBazaar().get(variant);
                    String var = variant.split("_")[1].toLowerCase();
                    response.put(var, price);
                }
                return ResponseEntity.ok(response);
            }
            default -> {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid type. Must be 'normal', 'enchanted', or 'gemstone'.");
            }
        }
    }

    @RequestMapping(value = "/status", method = RequestMethod.HEAD)
    public ResponseEntity<Void> getStatus() {
        return ResponseEntity.ok().build();
    }
}
