package org.university.m2info.loggingproject.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.university.m2info.loggingproject.model.ProductModel;
import org.university.m2info.loggingproject.model.UserModel;
import org.university.m2info.loggingproject.service.ProductService;
import org.university.m2info.loggingproject.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/products")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final UserService userService;

    /**
     * Fetch the UserModel from the path variable
     */
    @ModelAttribute
    public UserModel getUser(@PathVariable String userId) {
        return userService.getUserById(userId);
    }

    /** GET /api/users/{userId}/products */
    @GetMapping
    public List<ProductModel> getProducts(@ModelAttribute UserModel user) {
        return productService.displayProducts(user);
    }

    /** GET /api/users/{userId}/products/{productId} */
    @GetMapping("/{productId}")
    public ProductModel getProductById(@ModelAttribute UserModel user,
                                       @PathVariable String productId) {
        return productService.fetchProductById(user, productId);
    }

    /** POST /api/users/{userId}/products */
    @PostMapping
    public ProductModel addProduct(@ModelAttribute UserModel user,
                                   @RequestBody ProductModel product) {
        productService.addProduct(user, product);
        return product;
    }

    /** PUT /api/users/{userId}/products/{productId} */
    @PutMapping("/{productId}")
    public ProductModel updateProduct(@ModelAttribute UserModel user,
                                      @PathVariable String productId,
                                      @RequestBody ProductModel product) {
        product.setId(productId);
        productService.updateProduct(user, product);
        return product;
    }

    /** DELETE /api/users/{userId}/products/{productId} */
    @DeleteMapping("/{productId}")
    public void deleteProduct(@ModelAttribute UserModel user,
                              @PathVariable String productId) {
        productService.deleteProduct(user, productId);
    }

    /** GET /api/users/{userId}/products/expensive?minPrice=100 */
    @GetMapping("/expensive")
    public List<ProductModel> searchExpensiveProducts(
            @PathVariable String userId,
            @RequestParam double minPrice) {
        UserModel user = userService.getUserById(userId);
        return productService.searchExpensiveProducts(user, minPrice);
    }
}