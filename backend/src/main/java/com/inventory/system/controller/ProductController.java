package com.inventory.system.controller;

import com.inventory.system.model.Product;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<Product> getAll() {
        return service.getAllProducts();
    }
    
    @GetMapping("/{id}")
    public Product getById(@PathVariable String id) {
        return service.getProductById(id);
    }
    
    @PostMapping
    public Product create(@RequestBody Product product) {
        return service.createProduct(product);
    }
}
