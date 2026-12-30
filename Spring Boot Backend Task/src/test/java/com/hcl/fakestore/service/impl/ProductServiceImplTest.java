package com.hcl.fakestore.service.impl;

import com.hcl.fakestore.dto.ProductRequestDto;
import com.hcl.fakestore.dto.ProductResponseDto;
import com.hcl.fakestore.entity.Product;
import com.hcl.fakestore.exception.InvalidProductException;
import com.hcl.fakestore.exception.ProductNotFoundException;
import com.hcl.fakestore.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;
    private ProductRequestDto sampleRequest;

    @BeforeEach
    void setUp() {
        sampleProduct = new Product(
                1L,
                "Wireless Mouse",
                29.99,
                "Ergonomic wireless mouse with USB receiver",
                "electronics",
                "https://example.com/mouse.jpg"
        );
        sampleRequest = new ProductRequestDto(
                "Wireless Mouse",
                29.99,
                "Ergonomic wireless mouse with USB receiver",
                "electronics",
                "https://example.com/mouse.jpg"
        );
    }

    @Test
    void createProduct_returnsSavedProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponseDto result = productService.createProduct(sampleRequest);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Wireless Mouse");
        assertThat(result.getPrice()).isEqualTo(29.99);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getAllProducts_returnsList() {
        when(productRepository.findAll(any(Sort.class))).thenReturn(List.of(sampleProduct));

        List<ProductResponseDto> result = productService.getAllProducts(Sort.unsorted());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo("electronics");
    }

    @Test
    void getProducts_paginatedAndSorted_returnsPage() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("price").ascending());
        Page<Product> page = new PageImpl<>(List.of(sampleProduct), pageable, 1);
        when(productRepository.findAll(pageable)).thenReturn(page);

        Page<ProductResponseDto> result = productService.getProducts(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void getProducts_invalidSortField_throwsException() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("unknownField"));

        assertThatThrownBy(() -> productService.getProducts(pageable))
                .isInstanceOf(InvalidProductException.class)
                .hasMessageContaining("Invalid sort field");
    }

    @Test
    void getProductById_found_returnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        ProductResponseDto result = productService.getProductById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Wireless Mouse");
    }

    @Test
    void getProductById_notFound_throwsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateProduct_existing_updatesAndReturnsProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductRequestDto updateRequest = new ProductRequestDto(
                "Gaming Mouse",
                49.99,
                "High DPI RGB gaming mouse",
                "electronics",
                "https://example.com/gaming-mouse.jpg"
        );

        ProductResponseDto result = productService.updateProduct(1L, updateRequest);

        assertThat(result.getTitle()).isEqualTo("Gaming Mouse");
        assertThat(result.getPrice()).isEqualTo(49.99);
        verify(productRepository).save(sampleProduct);
    }

    @Test
    void deleteProduct_existing_deletesProduct() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteProduct_notFound_throwsException() {
        when(productRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> productService.deleteProduct(99L))
                .isInstanceOf(ProductNotFoundException.class);
    }
}
