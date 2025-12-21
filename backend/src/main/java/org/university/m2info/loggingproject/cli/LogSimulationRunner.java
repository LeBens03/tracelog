package org.university.m2info.loggingproject.cli;

import org.springframework.stereotype.Service;
import org.university.m2info.loggingproject.model.ProductModel;
import org.university.m2info.loggingproject.model.UserModel;
import org.university.m2info.loggingproject.service.ProductService;
import org.university.m2info.loggingproject.service.UserService;

import java.time.LocalDate;
import java.util.*;

@Service
public class LogSimulationRunner {

    private final ProductService productService;
    private final UserService userService;

    public LogSimulationRunner(ProductService productService, UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }

    /**
     * Run the log simulation.
     * @param highPriceThreshold minimum price considered for "expensive product" searches
     */
    public void run(double highPriceThreshold) {
        System.out.println("Starting log simulation with highPriceThreshold=" + highPriceThreshold);

        List<UserModel> users = List.of(
                userService.createOrGetUser("1", "Alice", 25, "alice@example.com", "secret"),
                userService.createOrGetUser("2", "Bob", 23, "bob@example.com", "secret"),
                userService.createOrGetUser("3", "Charlie", 24, "charlie@example.com", "secret"),
                userService.createOrGetUser("4", "David", 26, "david@example.com", "secret"),
                userService.createOrGetUser("5", "Eva", 22, "eva@example.com", "secret"),
                userService.createOrGetUser("6", "Frank", 28, "frank@example.com", "secret"),
                userService.createOrGetUser("7", "Grace", 27, "grace@example.com", "secret"),
                userService.createOrGetUser("8", "Hannah", 21, "hannah@example.com", "secret"),
                userService.createOrGetUser("9", "Ibrahim", 29, "ibrahim@example.com", "secret"),
                userService.createOrGetUser("10", "Julia", 24, "julia@example.com", "secret")
        );

        Random rand = new Random();

        for (UserModel user : users) {
            List<String> productIds = new ArrayList<>();

            for (int i = 0; i < 20; i++) {
                int action = rand.nextInt(9); // 0–8

                try {
                    switch (action) {
                        case 0 -> productService.displayProducts(user);

                        case 1 -> {
                            if (!productIds.isEmpty()) {
                                String id = productIds.get(rand.nextInt(productIds.size()));
                                productService.fetchProductById(user, id);
                            }
                        }

                        case 2 -> {
                            String newId = UUID.randomUUID().toString();
                            ProductModel p = ProductModel.builder()
                                    .id(newId)
                                    .name("Product-" + rand.nextInt(100))
                                    .price(5 + rand.nextDouble() * 195) // price 5–200
                                    .expirationDate(LocalDate.now().plusDays(rand.nextInt(365)))
                                    .build();
                            productService.addProduct(user, p);
                            productIds.add(newId);
                        }

                        case 3 -> {
                            if (!productIds.isEmpty()) {
                                String idToUpdate = productIds.get(rand.nextInt(productIds.size()));
                                ProductModel updated = ProductModel.builder()
                                        .id(idToUpdate)
                                        .name("Updated-" + rand.nextInt(100))
                                        .price(5 + rand.nextDouble() * 195)
                                        .expirationDate(LocalDate.now().plusDays(rand.nextInt(365)))
                                        .build();
                                productService.updateProduct(user, updated);
                            }
                        }

                        case 4 -> {
                            if (!productIds.isEmpty()) {
                                String idToDelete = productIds.remove(rand.nextInt(productIds.size()));
                                productService.deleteProduct(user, idToDelete);
                            }
                        }

                        // More frequent expensive searches
                        case 5, 6, 7, 8 -> {
                            // Random minPrice between 20–200, but at least highPriceThreshold
                            double minPrice = Math.max(highPriceThreshold, 20 + rand.nextDouble() * 180);
                            productService.searchExpensiveProducts(user, minPrice);
                        }
                    }
                } catch (Exception ignored) {
                    // optionally log ignored exceptions
                }
            }
        }

        System.out.println("Log simulation completed!");
    }
}