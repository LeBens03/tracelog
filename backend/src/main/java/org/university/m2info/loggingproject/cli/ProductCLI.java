package org.university.m2info.loggingproject.cli;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.university.m2info.loggingproject.exception.ProductAlreadyExistsException;
import org.university.m2info.loggingproject.exception.ProductNotFoundException;
import org.university.m2info.loggingproject.model.ProductModel;
import org.university.m2info.loggingproject.model.UserModel;
import org.university.m2info.loggingproject.service.ProductService;
import org.university.m2info.loggingproject.service.UserService;
import picocli.CommandLine.*;

import java.time.LocalDate;

@Component
@Command(
        name = "product",
        description = "Product CRUD CLI",
        mixinStandardHelpOptions = true
)
@RequiredArgsConstructor
public class ProductCLI implements Runnable {

    private final ProductService productService;
    private final UserService userService;

    @Option(names = "--userId", description = "ID of the user performing the operation", required = true)
    String userId;

    @Option(names = "--list", description = "List all products")
    boolean list;

    @Option(names = "--get", description = "Get product by ID")
    String getId;

    @Option(names = "--delete", description = "Delete product by ID")
    String deleteId;

    @Option(names = "--add", description = "Add a new product")
    boolean add;

    @Option(names = "--update", description = "Update a product by ID")
    String updateId;

    @Option(names = "--name") String name;
    @Option(names = "--price") Double price;
    @Option(names = "--expiration") String expiration;
    @Option(names = "--minPrice", description = "Search products with min price") Double minPrice;

    @Override
    public void run() {
        try {

            UserModel user = userService.getUserById(userId);

            if (list) {
                productService.displayProducts(user).forEach(System.out::println);
                return;
            }

            if (getId != null) {
                System.out.println(productService.fetchProductById(user, getId));
                return;
            }

            if (deleteId != null) {
                productService.deleteProduct(user, deleteId);
                System.out.println("Product deleted");
                return;
            }

            if (add) {
                ProductModel p = ProductModel.builder()
                        .name(name)
                        .price(price)
                        .expirationDate(LocalDate.parse(expiration))
                        .build();

                productService.addProduct(user, p);
                System.out.println("Product added!");
                return;
            }

            if (updateId != null) {
                ProductModel p = ProductModel.builder()
                        .name(name)
                        .price(price)
                        .expirationDate(LocalDate.parse(expiration))
                        .build();

                productService.updateProduct(user, p);
                System.out.println("Product updated!");
            }

            if (minPrice != null) {
                productService.searchExpensiveProducts(user, minPrice)
                        .forEach(System.out::println);
            }

        } catch (ProductNotFoundException | ProductAlreadyExistsException e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }
}