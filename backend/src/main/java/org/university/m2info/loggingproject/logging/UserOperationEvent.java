package org.university.m2info.loggingproject.logging;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Structured Log Event - Represents a single user operation log entry
 */
@Getter
@NoArgsConstructor
public class UserOperationEvent {
    private String timestamp;
    private String userId;
    private String userName;
    private String userEmail;
    private String operationType; // READ, WRITE, SEARCH
    private String action; // display, fetch, add, delete, update
    private String productId;
    private String productName;
    private Double productPrice;
    private String status; // SUCCESS, FAILURE
    private String exceptionMessage;
    private Long executionTimeMs;
    private String sessionId;


    /**
     * Convert event to JSON string
     */
    public String toJson() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }

    /**
     * Convert event to pretty JSON string
     */
    public String toPrettyJson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }

    @Override
    public String toString() {
        return toJson();
    }

    /**
     * Builder class for constructing UserOperationEvent
     */
    public static class Builder {
        private final UserOperationEvent event;
        private static final DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

        public Builder() {
            event = new UserOperationEvent();
            event.timestamp = LocalDateTime.now().format(formatter);
        }

        public Builder userId(String userId) {
            event.userId = userId;
            return this;
        }

        public Builder userName(String userName) {
            event.userName = userName;
            return this;
        }

        public Builder userEmail(String userEmail) {
            event.userEmail = userEmail;
            return this;
        }

        public Builder operationType(OperationType type) {
            event.operationType = type.name();
            return this;
        }

        public Builder action(String action) {
            event.action = action;
            return this;
        }

        public Builder productId(String productId) {
            event.productId = productId;
            return this;
        }

        public Builder productName(String productName) {
            event.productName = productName;
            return this;
        }

        public Builder productPrice(Double productPrice) {
            event.productPrice = productPrice;
            return this;
        }

        public Builder status(Status status) {
            event.status = status.name();
            return this;
        }

        public Builder exceptionMessage(String message) {
            event.exceptionMessage = message;
            return this;
        }

        public Builder executionTime(long milliseconds) {
            event.executionTimeMs = milliseconds;
            return this;
        }

        public Builder sessionId(String sessionId) {
            event.sessionId = sessionId;
            return this;
        }

        public Builder timestamp(LocalDateTime timestamp) {
            event.timestamp = timestamp.format(formatter);
            return this;
        }

        public UserOperationEvent build() {
            // Validation
            if (event.userId == null) {
                throw new IllegalStateException("userId is required");
            }
            if (event.operationType == null || event.operationType.isEmpty()) {
                throw new IllegalStateException("operationType is required");
            }
            if (event.action == null || event.action.isEmpty()) {
                throw new IllegalStateException("action is required");
            }

            return event;
        }
    }

    /**
     * Operation Type Enum
     */
    public enum OperationType {
        READ,
        WRITE,
        SEARCH
    }

    /**
     * Status Enum
     */
    public enum Status {
        SUCCESS,
        FAILURE
    }

    /**
     * Factory method for read operations
     */
    public static Builder readOperation(String userId, String userName, String userEmail) {
        return new Builder()
                .userId(userId)
                .userName(userName)
                .userEmail(userEmail)
                .operationType(OperationType.READ);
    }

    /**
     * Factory method for write operations
     */
    public static Builder writeOperation(String userId, String userName, String userEmail) {
        return new Builder()
                .userId(userId)
                .userName(userName)
                .userEmail(userEmail)
                .operationType(OperationType.WRITE);
    }

    /**
     * Factory method for search operations
     */
    public static Builder searchOperation(String userId, String userName, String userEmail) {
        return new Builder()
                .userId(userId)
                .userName(userName)
                .userEmail(userEmail)
                .operationType(OperationType.SEARCH);
    }
}
