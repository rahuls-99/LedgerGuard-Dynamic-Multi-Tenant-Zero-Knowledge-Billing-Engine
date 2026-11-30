package com.ledgerguard.security.signing;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "ledgerguard.security.signing")
public class SecurityPolicyProperties {

    private String mode = "OFF";
    private boolean requireSignedRequests = false;
    private int maxClockSkewSeconds = 300;
    private int nonceTtlSeconds = 600;
    private int maxBodyBytes = 1048576;
    private int maxActiveKeys = 5;
    private int defaultLifetimeDays = 365;
    private int maxLifetimeDays = 730;
    private int keyCacheSeconds = 30;
    private boolean debugCanonicalHash = false;
    private List<String> keyDenylist = new ArrayList<>();

    public SecurityPolicyProperties() {
    }

    public SecurityPolicyProperties(
            String mode,
            int maxClockSkewSeconds,
            int nonceTtlSeconds,
            int maxBodyBytes,
            int maxActiveKeys,
            int defaultLifetimeDays,
            int maxLifetimeDays,
            int keyCacheSeconds,
            boolean debugCanonicalHash,
            List<?> keyDenylist
    ) {
        this.mode = (mode == null || mode.isBlank()) ? "OFF" : mode.trim().toUpperCase();
        this.maxClockSkewSeconds = maxClockSkewSeconds > 0 ? maxClockSkewSeconds : 300;
        this.nonceTtlSeconds = nonceTtlSeconds > 0 ? nonceTtlSeconds : 600;
        this.maxBodyBytes = maxBodyBytes > 0 ? maxBodyBytes : 1048576;
        this.maxActiveKeys = maxActiveKeys > 0 ? maxActiveKeys : 5;
        this.defaultLifetimeDays = defaultLifetimeDays > 0 ? defaultLifetimeDays : 365;
        this.maxLifetimeDays = maxLifetimeDays > 0 ? maxLifetimeDays : 730;
        this.keyCacheSeconds = keyCacheSeconds > 0 ? keyCacheSeconds : 30;
        this.debugCanonicalHash = debugCanonicalHash;
        if (keyDenylist == null) {
            this.keyDenylist = new ArrayList<>();
        } else {
            List<String> normalized = new ArrayList<>();
            for (Object item : keyDenylist) {
                if (item != null) normalized.add(item.toString());
            }
            this.keyDenylist = List.copyOf(normalized);
        }
    }

    public String mode() { return mode; }
    public int maxClockSkewSeconds() { return maxClockSkewSeconds; }
    public int nonceTtlSeconds() { return nonceTtlSeconds; }
    public int maxBodyBytes() { return maxBodyBytes; }
    public int maxActiveKeys() { return maxActiveKeys; }
    public int defaultLifetimeDays() { return defaultLifetimeDays; }
    public int maxLifetimeDays() { return maxLifetimeDays; }
    public int keyCacheSeconds() { return keyCacheSeconds; }
    public boolean debugCanonicalHash() { return debugCanonicalHash; }
    public List<String> keyDenylist() { return keyDenylist == null ? List.of() : keyDenylist; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public boolean isRequireSignedRequests() { return requireSignedRequests; }
    public void setRequireSignedRequests(boolean requireSignedRequests) { this.requireSignedRequests = requireSignedRequests; }

    public int getMaxClockSkewSeconds() { return maxClockSkewSeconds; }
    public void setMaxClockSkewSeconds(int maxClockSkewSeconds) { this.maxClockSkewSeconds = maxClockSkewSeconds; }

    public int getNonceTtlSeconds() { return nonceTtlSeconds; }
    public void setNonceTtlSeconds(int nonceTtlSeconds) { this.nonceTtlSeconds = nonceTtlSeconds; }

    public int getMaxBodyBytes() { return maxBodyBytes; }
    public void setMaxBodyBytes(int maxBodyBytes) { this.maxBodyBytes = maxBodyBytes; }

    public int getMaxActiveKeys() { return maxActiveKeys; }
    public void setMaxActiveKeys(int maxActiveKeys) { this.maxActiveKeys = maxActiveKeys; }

    public int getDefaultLifetimeDays() { return defaultLifetimeDays; }
    public void setDefaultLifetimeDays(int defaultLifetimeDays) { this.defaultLifetimeDays = defaultLifetimeDays; }

    public int getMaxLifetimeDays() { return maxLifetimeDays; }
    public void setMaxLifetimeDays(int maxLifetimeDays) { this.maxLifetimeDays = maxLifetimeDays; }

    public int getKeyCacheSeconds() { return keyCacheSeconds; }
    public void setKeyCacheSeconds(int keyCacheSeconds) { this.keyCacheSeconds = keyCacheSeconds; }

    public boolean isDebugCanonicalHash() { return debugCanonicalHash; }
    public void setDebugCanonicalHash(boolean debugCanonicalHash) { this.debugCanonicalHash = debugCanonicalHash; }

    public List<String> getKeyDenylist() { return keyDenylist; }
    public void setKeyDenylist(List<String> keyDenylist) { this.keyDenylist = keyDenylist; }
}