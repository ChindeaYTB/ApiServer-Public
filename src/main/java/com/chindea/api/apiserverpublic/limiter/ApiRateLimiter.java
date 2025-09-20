package com.chindea.api.apiserverpublic.limiter;

import org.springframework.stereotype.Component;

@Component
public class ApiRateLimiter {
    // Demo: no real rate limiting. Return true only if we want to simulate throttling.
    public boolean tryConsumeGetToken() { return false; }
    public boolean tryConsumePlayer(String uuid) { return false; }
    public boolean tryConsumeCollection() { return false; }
    public boolean tryConsumeBazaar() { return false; }
}
