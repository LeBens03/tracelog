package org.university.m2info.loggingproject.logging;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Profile Statistics - Detailed metrics for user behavior
 */
@Getter
class ProfileStatistics {
    private int readOperations;
    private int writeOperations;
    private int displayOperations;
    private int fetchOperations;
    private int addOperations;
    private int deleteOperations;
    private int updateOperations;
    private int successfulOperations;
    private int failedOperations;
    private int expensiveProductSearches;
    private double averageProductPrice;
    private double maxProductPrice;
    private double minProductPrice;
    @Setter
    private double highPriceThreshold; // Configurable threshold
    private final Map<String, Integer> productAccessFrequency;
    private final List<String> failedOperationReasons;

    public ProfileStatistics() {
        this.productAccessFrequency = new HashMap<>();
        this.failedOperationReasons = new ArrayList<>();
        this.minProductPrice = Double.MAX_VALUE;
        this.maxProductPrice = 0.0;
    }

    // Read/Write operations
    public void incrementReadOperations() { readOperations++; }
    public void incrementWriteOperations() { writeOperations++; }

    // Specific action counts
    public void incrementDisplayOperations() { displayOperations++; }
    public void incrementFetchOperations() { fetchOperations++; }
    public void incrementAddOperations() { addOperations++; }
    public void incrementDeleteOperations() { deleteOperations++; }
    public void incrementUpdateOperations() { updateOperations++; }

    // Success/Failure tracking
    public void incrementSuccessfulOperations() { successfulOperations++; }
    public void incrementFailedOperations() { failedOperations++; }
    public void addFailedOperationReason(String reason) {
        failedOperationReasons.add(reason);
    }

    // Price tracking
    public void updatePriceStatistics(double price) {
        if (price > maxProductPrice) maxProductPrice = price;
        if (price < minProductPrice) minProductPrice = price;

        // Update average (simplified - could use running average)
        int totalPriceOps = fetchOperations + displayOperations;
        if (totalPriceOps > 0) {
            averageProductPrice = ((averageProductPrice * (totalPriceOps - 1)) + price) / totalPriceOps;
        } else {
            averageProductPrice = price;
        }

        if (price > highPriceThreshold) {
            expensiveProductSearches++;
        }
    }


    public double getMinProductPrice() { return minProductPrice == Double.MAX_VALUE ? 0.0 : minProductPrice; }

    // Product access frequency
    public void recordProductAccess(String productId) {
        productAccessFrequency.put(productId,
                productAccessFrequency.getOrDefault(productId, 0) + 1);
    }

    public List<String> getMostAccessedProducts(int limit) {
        return productAccessFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toList());
    }

    // Total operations
    public int getTotalOperations() {
        return readOperations + writeOperations;
    }

    // Success rate
    public double getSuccessRate() {
        int total = successfulOperations + failedOperations;
        return total > 0 ? (double) successfulOperations / total * 100 : 0.0;
    }
}
