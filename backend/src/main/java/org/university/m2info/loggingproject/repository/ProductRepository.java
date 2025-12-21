package org.university.m2info.loggingproject.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.university.m2info.loggingproject.model.ProductModel;

import java.util.List;

public interface ProductRepository extends MongoRepository<ProductModel, String> {
    // Finds all products with minPrice greater than or equal to the given value
    List<ProductModel> findByPriceGreaterThanEqual(double minPrice);
}
