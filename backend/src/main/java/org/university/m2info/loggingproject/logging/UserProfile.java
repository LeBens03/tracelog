package org.university.m2info.loggingproject.logging;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.Data;

import java.util.*;

/**
 * User Profile Model - Represents a user's behavioral profile
 */
@Data
public class UserProfile {
    private String userId;
    private String userName;
    private String userEmail;
    private ProfileType profileType;
    private ProfileStatistics statistics;
    private List<String> topProducts;
    private String generatedAt;

    public enum ProfileType {
        READ_HEAVY,      // Mostly performs read operations
        WRITE_HEAVY,     // Mostly performs write operations
        PRICE_SEARCHER,  // Searches for expensive products
        BALANCED         // Balanced read/write operations
    }

    public UserProfile(String userId, String userName, String userEmail, double highPriceThreshold) {
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.statistics = new ProfileStatistics();
        this.statistics.setHighPriceThreshold(highPriceThreshold);
        this.topProducts = new ArrayList<>();
        this.generatedAt = new Date().toString();
    }

    /**
     * Determine a profile type based on statistics
     */
    public void determineProfileType() {
        int totalOps = statistics.getTotalOperations();
        if (totalOps == 0) {
            this.profileType = ProfileType.BALANCED;
            return;
        }

        double readRatio = (double) statistics.getReadOperations() / totalOps;
        double writeRatio = (double) statistics.getWriteOperations() / totalOps;

        // Check if a user frequently searches for expensive products
        if (statistics.getAverageProductPrice() > statistics.getHighPriceThreshold()
                && statistics.getExpensiveProductSearches() > totalOps * 0.3) {
            this.profileType = ProfileType.PRICE_SEARCHER;
        }
        // Read-heavy: more than 70% reads
        else if (readRatio > 0.70) {
            this.profileType = ProfileType.READ_HEAVY;
        }
        // Write-heavy: more than 60% writes
        else if (writeRatio > 0.60) {
            this.profileType = ProfileType.WRITE_HEAVY;
        }
        else {
            this.profileType = ProfileType.BALANCED;
        }
    }

    /**
     * Convert profile to JSON string
     */
    public String toJson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }

    /**
     * Create profile from JSON string
     */
    public static UserProfile fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, UserProfile.class);
    }

    @Override
    public String toString() {
        return String.format("UserProfile[%s - %s - %s: %d ops]",
                userId, userName, profileType, statistics.getTotalOperations());
    }
}