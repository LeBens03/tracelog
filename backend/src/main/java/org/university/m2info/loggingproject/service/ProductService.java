package org.university.m2info.loggingproject.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.university.m2info.loggingproject.exception.ProductAlreadyExistsException;
import org.university.m2info.loggingproject.exception.ProductNotFoundException;
import org.university.m2info.loggingproject.logging.UserOperationEvent;
import org.university.m2info.loggingproject.model.ProductModel;
import org.university.m2info.loggingproject.model.UserModel;
import org.university.m2info.loggingproject.repository.ProductRepository;

import java.util.List;

@Service
public class ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;

    public ProductService(ProductRepository repository) {
        this.productRepository = repository;
    }

    /**
     * Display all products (READ operation)
     */
    public List<ProductModel> displayProducts(UserModel user) {
        long startTime = System.currentTimeMillis();
        UserOperationEvent.Builder eventBuilder = UserOperationEvent
                .readOperation(user.getId(), user.getName(), user.getEmail())
                .action("display");

        try {
            List<ProductModel> products = productRepository.findAll();

            double avgPrice = products.stream()
                    .mapToDouble(ProductModel::getPrice)
                    .average()
                    .orElse(0.0);

            long executionTime = System.currentTimeMillis() - startTime;

            UserOperationEvent event = eventBuilder
                    .productPrice(avgPrice)
                    .status(UserOperationEvent.Status.SUCCESS)
                    .executionTime(executionTime)
                    .build();

            logger.info(event.toJson());
            return products;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;

            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();

            logger.error(event.toJson(), e);
            throw new RuntimeException("Failed to display products", e);
        }
    }

    /**
     * Fetch product by ID (READ operation)
     */
    public ProductModel fetchProductById(UserModel user, String productId) {
        long startTime = System.currentTimeMillis();
        UserOperationEvent.Builder eventBuilder = UserOperationEvent
                .readOperation(user.getId(), user.getName(), user.getEmail())
                .action("fetch")
                .productId(productId);

        try {
            ProductModel product = productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));

            long executionTime = System.currentTimeMillis() - startTime;

            UserOperationEvent event = eventBuilder
                    .productName(product.getName())
                    .productPrice(product.getPrice())
                    .status(UserOperationEvent.Status.SUCCESS)
                    .executionTime(executionTime)
                    .build();

            logger.info(event.toJson());
            return product;

        } catch (ProductNotFoundException e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.warn(event.toJson());
            throw e;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.error(event.toJson(), e);
            throw new RuntimeException("Failed to fetch product", e);
        }
    }

    /**
     * Add a new product (WRITE operation)
     */
    public void addProduct(UserModel user, ProductModel product) {
        long startTime = System.currentTimeMillis();
        UserOperationEvent.Builder eventBuilder = UserOperationEvent
                .writeOperation(user.getId(), user.getName(), user.getEmail())
                .action("add")
                .productId(product.getId())
                .productName(product.getName())
                .productPrice(product.getPrice());

        try {
            if (product.getId() != null && productRepository.existsById(product.getId())) {
                throw new ProductAlreadyExistsException(product.getId());
            }

            productRepository.save(product);

            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.SUCCESS)
                    .executionTime(executionTime)
                    .build();

            logger.info(event.toJson());

        } catch (ProductAlreadyExistsException e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.warn(event.toJson());
            throw e;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.error(event.toJson(), e);
            throw new RuntimeException("Failed to add product", e);
        }
    }

    /**
     * Delete product by ID (WRITE operation)
     */
    public void deleteProduct(UserModel user, String productId) {
        long startTime = System.currentTimeMillis();
        UserOperationEvent.Builder eventBuilder = UserOperationEvent
                .writeOperation(user.getId(), user.getName(), user.getEmail())
                .action("delete")
                .productId(productId);

        try {
            ProductModel product = productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));

            productRepository.deleteById(productId);

            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .productName(product.getName())
                    .productPrice(product.getPrice())
                    .status(UserOperationEvent.Status.SUCCESS)
                    .executionTime(executionTime)
                    .build();

            logger.info(event.toJson());

        } catch (ProductNotFoundException e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.warn(event.toJson());
            throw e;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.error(event.toJson(), e);
            throw new RuntimeException("Failed to delete product", e);
        }
    }

    /**
     * Update product information (WRITE operation)
     */
    public void updateProduct(UserModel user, ProductModel updatedProduct) {
        long startTime = System.currentTimeMillis();
        UserOperationEvent.Builder eventBuilder = UserOperationEvent
                .writeOperation(user.getId(), user.getName(), user.getEmail())
                .action("update")
                .productId(updatedProduct.getId())
                .productName(updatedProduct.getName())
                .productPrice(updatedProduct.getPrice());

        try {
            productRepository.findById(updatedProduct.getId())
                    .orElseThrow(() -> new ProductNotFoundException(updatedProduct.getId()));

            productRepository.save(updatedProduct);

            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.SUCCESS)
                    .executionTime(executionTime)
                    .build();

            logger.info(event.toJson());

        } catch (ProductNotFoundException e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.warn(event.toJson());
            throw e;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.error(event.toJson(), e);
            throw new RuntimeException("Failed to update product", e);
        }
    }

    /**
     * Search for expensive products (SEARCH operation)
     */
    public List<ProductModel> searchExpensiveProducts(UserModel user, double minPrice) {
        long startTime = System.currentTimeMillis();
        UserOperationEvent.Builder eventBuilder = UserOperationEvent
                .searchOperation(user.getId(), user.getName(), user.getEmail())
                .action("search_expensive")
                .productPrice(minPrice);

        try {
            List<ProductModel> products = productRepository.findByPriceGreaterThanEqual(minPrice);

            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.SUCCESS)
                    .executionTime(executionTime)
                    .build();

            logger.info(event.toJson());
            return products;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            UserOperationEvent event = eventBuilder
                    .status(UserOperationEvent.Status.FAILURE)
                    .exceptionMessage(e.getMessage())
                    .executionTime(executionTime)
                    .build();
            logger.error(event.toJson(), e);
            throw new RuntimeException("Failed to search products", e);
        }
    }
}