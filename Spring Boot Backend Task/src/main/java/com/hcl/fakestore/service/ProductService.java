package com.hcl.fakestore.service;

import com.hcl.fakestore.dto.ProductRequestDto;
import com.hcl.fakestore.dto.ProductResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface ProductService {

    ProductResponseDto createProduct(ProductRequestDto requestDto);

    List<ProductResponseDto> getAllProducts(Sort sort);

    Page<ProductResponseDto> getProducts(Pageable pageable);

    ProductResponseDto getProductById(Long id);

    ProductResponseDto updateProduct(Long id, ProductRequestDto requestDto);

    void deleteProduct(Long id);
}
