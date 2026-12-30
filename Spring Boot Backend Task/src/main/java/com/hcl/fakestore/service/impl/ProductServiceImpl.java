package com.hcl.fakestore.service.impl;

import com.hcl.fakestore.dto.ProductRequestDto;
import com.hcl.fakestore.dto.ProductResponseDto;
import com.hcl.fakestore.entity.Product;
import com.hcl.fakestore.exception.InvalidProductException;
import com.hcl.fakestore.exception.ProductNotFoundException;
import com.hcl.fakestore.repository.ProductRepository;
import com.hcl.fakestore.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "title", "price", "category", "description");

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public ProductResponseDto createProduct(ProductRequestDto requestDto) {
        Product product = toEntity(requestDto);
        Product saved = productRepository.save(product);
        log.info("Created product with id {}", saved.getId());
        return toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDto> getAllProducts(Sort sort) {
        validateSort(sort);
        return productRepository.findAll(sort).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponseDto> getProducts(Pageable pageable) {
        if (pageable.getPageNumber() < 0) {
            throw new InvalidProductException("Page index must not be negative");
        }
        if (pageable.getPageSize() <= 0 || pageable.getPageSize() > 100) {
            throw new InvalidProductException("Page size must be between 1 and 100");
        }
        validateSort(pageable.getSort());
        return productRepository.findAll(pageable).map(this::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return toResponseDto(product);
    }

    @Override
    @Transactional
    public ProductResponseDto updateProduct(Long id, ProductRequestDto requestDto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        existing.setTitle(requestDto.getTitle().trim());
        existing.setPrice(requestDto.getPrice());
        existing.setDescription(requestDto.getDescription().trim());
        existing.setCategory(requestDto.getCategory().trim());
        existing.setImage(requestDto.getImage().trim());

        Product updated = productRepository.save(existing);
        log.info("Updated product with id {}", updated.getId());
        return toResponseDto(updated);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
        log.info("Deleted product with id {}", id);
    }

    private void validateSort(Sort sort) {
        if (sort == null || sort.isUnsorted()) {
            return;
        }
        for (Sort.Order order : sort) {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new InvalidProductException(
                        "Invalid sort field '" + order.getProperty()
                                + "'. Allowed fields: " + String.join(", ", ALLOWED_SORT_FIELDS));
            }
        }
    }

    private Product toEntity(ProductRequestDto dto) {
        return new Product(
                null,
                dto.getTitle().trim(),
                dto.getPrice(),
                dto.getDescription().trim(),
                dto.getCategory().trim(),
                dto.getImage().trim()
        );
    }

    private ProductResponseDto toResponseDto(Product product) {
        return new ProductResponseDto(
                product.getId(),
                product.getTitle(),
                product.getPrice(),
                product.getDescription(),
                product.getCategory(),
                product.getImage()
        );
    }
}
