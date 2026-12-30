package com.hcl.fakestore.service;

import com.hcl.fakestore.dto.FakeStoreProductDto;

import java.util.List;

public interface FakeStoreService {

    List<FakeStoreProductDto> getAllProducts();

    FakeStoreProductDto getProductById(Long id);

    List<String> getAllCategories();

    List<FakeStoreProductDto> getProductsByCategory(String category);
}
