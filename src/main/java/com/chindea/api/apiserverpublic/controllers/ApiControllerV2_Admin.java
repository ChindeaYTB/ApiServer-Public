package com.chindea.api.apiserverpublic.controllers;

import com.chindea.api.apiserverpublic.service.BazaarAmountManager;
import com.chindea.api.apiserverpublic.service.BazaarNameManager;
import com.chindea.api.apiserverpublic.service.CollectionNameManager;
import com.chindea.api.apiserverpublic.service.PriceManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/v2")
public class ApiControllerV2_Admin {

    private final CollectionNameManager collectionNameManager;
    private final BazaarNameManager bazaarNameManager;
    private final BazaarAmountManager bazaarAmountManager;
    private final PriceManager priceManager;
    private final String adminToken;

    public ApiControllerV2_Admin(CollectionNameManager collectionNameManager,
                                 BazaarNameManager bazaarNameManager,
                                 BazaarAmountManager bazaarAmountManager,
                                 PriceManager priceManager,
                                 @Value("${ADMIN_TOKEN:demo-admin-token}") String adminToken) {
        this.collectionNameManager = collectionNameManager;
        this.bazaarNameManager = bazaarNameManager;
        this.bazaarAmountManager = bazaarAmountManager;
        this.priceManager = priceManager;
        this.adminToken = adminToken;
    }

    private String decodeBase64Token(String encodedToken) {
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(encodedToken);
            return new String(decodedBytes);
        } catch (IllegalArgumentException e) {
            return "";
        }
    }

    @PutMapping("/update-collection")
    public ResponseEntity<?> updateCollection(
            @RequestHeader("Authorization") String token,
            @RequestHeader("X-ACTION") String action,
            @RequestParam String category,
            @RequestParam String collection
    ) {
        if (!decodeBase64Token(token).equals(this.adminToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token.");
        }
        if (action == null || action.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Action header is required.");
        }
        if (category == null || category.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Category header is required.");
        }
        if (collection == null || collection.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Collection header is required.");
        }
        if (action.equals("add")) {
            if (collectionNameManager.addCollection(category, collection)) {
                return ResponseEntity.ok("Collection successfully added.");
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Collection already exists in this category.");
            }
        } else if (action.equals("remove")) {
            if (collectionNameManager.removeCollection(category, collection)) {
                return ResponseEntity.ok("Collection successfully removed.");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Collection not found in this category.");
            }
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid action.");
        }
    }

    @PutMapping("/update-hypixel-collections")
    public ResponseEntity<?> updateHypixelCollection(
            @RequestHeader("Authorization") String token,
            @RequestHeader("X-ACTION") String action,
            @RequestParam String collectionName,
            @RequestParam String hypixelCollection
    ) {
        if (!decodeBase64Token(token).equals(this.adminToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token.");
        }
        if (action == null || action.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Action header is required.");
        }
        if (collectionName == null || collectionName.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Collection name header is required.");
        }
        if (hypixelCollection == null || hypixelCollection.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Hypixel collection header is required.");
        }
        switch (action) {
            case "add" -> {
                if (collectionNameManager.addHypixelCollection(collectionName, hypixelCollection)) {
                    return ResponseEntity.ok("Hypixel collection successfully added.");
                } else {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body("Hypixel collection already exists.");
                }
            }
            case "remove" -> {
                if (collectionNameManager.removeHypixelCollection(collectionName)) {
                    return ResponseEntity.ok("Hypixel collection successfully removed.");
                } else {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Hypixel collection doesn't exist.");
                }
            }
            case "update" -> {
                if (collectionNameManager.updateHypixelCollection(collectionName, hypixelCollection)) {
                    return ResponseEntity.ok("Hypixel collection successfully updated.");
                } else {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Hypixel collection doesn't exist.");
                }
            }
            default -> {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid action.");
            }
        }
    }
}
