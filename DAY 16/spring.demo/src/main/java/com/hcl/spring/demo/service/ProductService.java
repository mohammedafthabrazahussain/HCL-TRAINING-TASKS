package com.hcl.spring.demo.service;

import com.hcl.spring.demo.model.Product;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ProductService {

    private final List<Product> inventory = new CopyOnWriteArrayList<>();

    public Product saveProduct(Product product) {
        inventory.add(product);
        return product;
    }

    public List<Product> fetchProducts() {
        return List.copyOf(inventory);
    }
}
