package org.university.m2info.loggingproject.logging;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Log Parser - Parses JSON logs and creates user profiles
 */
@NoArgsConstructor
public class LogParser {
    private final Map<String, UserProfile> userProfiles = new HashMap<>();
    private Gson gson = new Gson();
    @Setter
    private double highPriceThreshold;

    /**
     * Parse log file and generate user profiles
     */
    public void parseLogFile(String logFilePath) throws IOException {
        System.out.println("Parsing log file: " + logFilePath);

        List<String> lines = Files.readAllLines(Paths.get(logFilePath));

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            try {
                processLogEntry(line);
            } catch (Exception e) {
                System.err.println("Error processing log line: " + e.getMessage());
                System.err.println("Line: " + line);
            }
        }

        System.out.println("Parsed " + lines.size() + " log entries");
        System.out.println("Generated " + userProfiles.size() + " user profiles");
    }

    /**
     * Process a single log entry
     */
    private void processLogEntry(String jsonLine) {
        // TODO: Refactor to use fromJson method of UserProfile
        JsonObject logEntry = JsonParser.parseString(jsonLine).getAsJsonObject();

        // Extract user information
        String userId = getJsonString(logEntry, "userId");
        String userName = getJsonString(logEntry, "userName");
        String userEmail = getJsonString(logEntry, "userEmail");

        // Get or create a user profile
        UserProfile profile = userProfiles.computeIfAbsent(userId,
                id -> new UserProfile(id, userName, userEmail, highPriceThreshold));

        // Extract operation information
        String operationType = getJsonString(logEntry, "operationType");
        String action = getJsonString(logEntry, "action");
        String status = getJsonString(logEntry, "status");
        String productId = getJsonString(logEntry, "productId");

        // Update profile statistics
        ProfileStatistics stats = profile.getStatistics();

        // Track operation type
        if ("READ".equalsIgnoreCase(operationType)) {
            stats.incrementReadOperations();
        } else if ("WRITE".equalsIgnoreCase(operationType)) {
            stats.incrementWriteOperations();
        }

        // Track specific actions
        switch (Objects.requireNonNull(action).toLowerCase()) {
            case "display":
                stats.incrementDisplayOperations();
                break;
            case "fetch":
                stats.incrementFetchOperations();
                break;
            case "add":
                stats.incrementAddOperations();
                break;
            case "delete":
                stats.incrementDeleteOperations();
                break;
            case "update":
                stats.incrementUpdateOperations();
                break;
        }

        // Track success/failure
        if ("SUCCESS".equalsIgnoreCase(status)) {
            stats.incrementSuccessfulOperations();
        } else if ("FAILURE".equalsIgnoreCase(status)) {
            stats.incrementFailedOperations();
            String errorMsg = getJsonString(logEntry, "exceptionMessage");
            if (errorMsg != null) {
                stats.addFailedOperationReason(errorMsg);
            }
        }

        // Track product access
        if (productId != null && !productId.isEmpty()) {
            stats.recordProductAccess(productId);
        }

        // Track price information
        if (logEntry.has("productPrice") && !logEntry.get("productPrice").isJsonNull()) {
            double price = logEntry.get("productPrice").getAsDouble();
            stats.updatePriceStatistics(price);
        }
    }

    /**
     * Helper method to safely extract string from JSON
     */
    private String getJsonString(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return null;
    }

    /**
     * Finalize all user profiles (determine profile types)
     */
    public void finalizeProfiles() {
        for (UserProfile profile : userProfiles.values()) {
            profile.determineProfileType();

            // Set top accessed products
            List<String> topProducts = profile.getStatistics()
                    .getMostAccessedProducts(5);
            profile.setTopProducts(topProducts);
        }
    }

    /**
     * Get all user profiles
     */
    public Collection<UserProfile> getAllProfiles() {
        return userProfiles.values();
    }

    /**
     * Get profiles by type
     */
    public List<UserProfile> getProfilesByType(UserProfile.ProfileType type) {
        return userProfiles.values().stream()
                .filter(p -> p.getProfileType() == type)
                .collect(Collectors.toList());
    }

    /**
     * Save all profiles to JSON files
     */
    public void saveProfiles(String outputDirectory) throws IOException {
        Path outputPath = Paths.get(outputDirectory);
        if (!Files.exists(outputPath)) {
            Files.createDirectories(outputPath);
        }

        // Save individual profiles
        for (UserProfile profile : userProfiles.values()) {
            String fileName = String.format("profile_%s_%s.json",
                    profile.getUserId(),
                    profile.getProfileType().toString().toLowerCase());
            Path filePath = outputPath.resolve(fileName);

            Files.write(filePath, profile.toJson().getBytes());
        }

        // Save a summary file
        saveSummaryReport(outputPath);

        System.out.println("Profiles saved to: " + outputDirectory);
    }

    /**
     * Save a summary report of all profiles
     */
    private void saveSummaryReport(Path outputPath) throws IOException {
        StringBuilder report = new StringBuilder();
        report.append("=== USER PROFILE SUMMARY REPORT ===\n\n");
        report.append("Total Users: ").append(userProfiles.size()).append("\n\n");

        // Group by profile type
        Map<UserProfile.ProfileType, Long> typeCounts = userProfiles.values().stream()
                .collect(Collectors.groupingBy(
                        UserProfile::getProfileType,
                        Collectors.counting()));

        report.append("Profile Distribution:\n");
        for (Map.Entry<UserProfile.ProfileType, Long> entry : typeCounts.entrySet()) {
            report.append(String.format("  - %s: %d users (%.1f%%)\n",
                    entry.getKey(),
                    entry.getValue(),
                    entry.getValue() * 100.0 / userProfiles.size()));
        }
        report.append("\n");

        // Detailed profiles
        report.append("=== DETAILED PROFILES ===\n\n");

        for (UserProfile.ProfileType type : UserProfile.ProfileType.values()) {
            List<UserProfile> profiles = getProfilesByType(type);
            if (profiles.isEmpty()) continue;

            report.append(String.format("\n--- %s USERS ---\n", type));
            for (UserProfile profile : profiles) {
                report.append(formatProfileSummary(profile));
            }
        }

        Files.write(outputPath.resolve("profile_summary.txt"),
                report.toString().getBytes());
    }

    /**
     * Format a profile summary for the report
     */
    private String formatProfileSummary(UserProfile profile) {
        ProfileStatistics stats = profile.getStatistics();
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("\nUser: %s (%s)\n",
                profile.getUserName(), profile.getUserId()));
        sb.append(String.format("  Email: %s\n", profile.getUserEmail()));
        sb.append(String.format("  Profile Type: %s\n", profile.getProfileType()));
        sb.append(String.format("  Total Operations: %d\n", stats.getTotalOperations()));
        sb.append(String.format("    - Read: %d (%.1f%%)\n",
                stats.getReadOperations(),
                stats.getTotalOperations() > 0 ?
                        stats.getReadOperations() * 100.0 / stats.getTotalOperations() : 0));
        sb.append(String.format("    - Write: %d (%.1f%%)\n",
                stats.getWriteOperations(),
                stats.getTotalOperations() > 0 ?
                        stats.getWriteOperations() * 100.0 / stats.getTotalOperations() : 0));
        sb.append(String.format("  Success Rate: %.1f%%\n", stats.getSuccessRate()));

        if (stats.getAverageProductPrice() > 0) {
            sb.append(String.format("  Avg Product Price: $%.2f\n",
                    stats.getAverageProductPrice()));
            sb.append(String.format("  Max Product Price: $%.2f\n",
                    stats.getMaxProductPrice()));
            sb.append(String.format("  Expensive Product Searches: %d\n",
                    stats.getExpensiveProductSearches()));
        }

        if (!profile.getTopProducts().isEmpty()) {
            sb.append("  Top Products: ");
            sb.append(String.join(", ", profile.getTopProducts()));
            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * Print profile statistics to console
     */
    public void printStatistics() {
        System.out.println("\n=== PROFILE STATISTICS ===");
        System.out.println("Total users: " + userProfiles.size());

        for (UserProfile.ProfileType type : UserProfile.ProfileType.values()) {
            List<UserProfile> profiles = getProfilesByType(type);
            System.out.printf("%s: %d users%n", type, profiles.size());
        }
    }

    /**
     * Main method for testing
     */
    public static void main(String[] args) {
        try {
            LogParser parser = new LogParser();

            // Parse the log file
            parser.parseLogFile("logs/user-operations.json");

            // Finalize profiles
            parser.finalizeProfiles();

            // Print statistics
            parser.printStatistics();

            // Save profiles
            parser.saveProfiles("profiles");

            System.out.println("\nProfile generation completed successfully!");

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
