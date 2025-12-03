package com.rentalmarket.backend.controller;

import com.rentalmarket.backend.model.Product;
import com.rentalmarket.backend.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // ✅ GET /api/products?category=...
    @GetMapping
    public List<Product> getAllOrByCategory(@RequestParam(required = false) String category) {
        if (category != null && !category.isEmpty()) {
            System.out.println("🔍 Query Param - Category: " + category);
            return service.getByCategory(category);
        }
        return service.getAll();
    }

    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        return service.save(product);
    }

    @PostMapping("/batch")
    public ResponseEntity<List<Product>> addProductsBatch(@RequestBody List<Product> products) {
        if (products == null || products.isEmpty()) {
            return ResponseEntity.badRequest().body(null); // Bad request if no products are sent
        }
        try {
            List<Product> savedProducts = service.saveAll(products);
            return ResponseEntity.ok(savedProducts); // Return saved products with 200 OK
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null); // Internal Server Error if saving fails
        }
    }

    @GetMapping("/category/{category}")
    public List<Product> getByCategoryPath(@PathVariable String category) {
        System.out.println("🔍 Path Variable - Category: " + category);
        return service.getByCategory(category);
    }

    @GetMapping("/subcategory/{subcategory}")
    public List<Product> getBySubCategory(@PathVariable String subcategory) {
        return service.getBySubCategory(subcategory);
    }

    @DeleteMapping(value = "/batch", consumes = "application/json")
    public ResponseEntity<Void> deleteProducts(@RequestBody List<Long> ids) {
        service.deleteAllById(ids);
        return ResponseEntity.noContent().build();
    }
    
}
