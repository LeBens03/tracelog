package org.university.m2info.loggingproject.model;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "products")
@Data
@Builder
public class ProductModel {
    @Id
    private String id;
    private String name;
    private double price;
    private LocalDate expirationDate;
}
