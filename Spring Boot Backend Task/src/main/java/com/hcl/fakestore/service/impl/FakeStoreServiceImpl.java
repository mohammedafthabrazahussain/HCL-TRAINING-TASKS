package com.hcl.fakestore.service.impl;

import com.hcl.fakestore.client.FakeStoreClient;
import com.hcl.fakestore.dto.FakeStoreProductDto;
import com.hcl.fakestore.exception.InvalidProductException;
import com.hcl.fakestore.service.FakeStoreService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FakeStoreServiceImpl implements FakeStoreService {

    private final FakeStoreClient fakeStoreClient;

    public FakeStoreServiceImpl(FakeStoreClient fakeStoreClient) {
        this.fakeStoreClient = fakeStoreClient;
    }

    @Override
    public List<FakeStoreProductDto> getAllProducts() {
        return fakeStoreClient.fetchAllProducts();
    }

    @Override
    public FakeStoreProductDto getProductById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidProductException("Product id must be a positive number");
        }
        return fakeStoreClient.fetchProductById(id);
    }

    @Override
    public List<String> getAllCategories() {
        return fakeStoreClient.fetchCategories();
    }

    @Override
    public List<FakeStoreProductDto> getProductsByCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new InvalidProductException("Category must not be blank");
        }
        return fakeStoreClient.fetchProductsByCategory(category.trim());
    }
}
