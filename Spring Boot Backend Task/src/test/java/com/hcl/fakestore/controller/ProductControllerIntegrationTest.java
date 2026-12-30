package com.hcl.fakestore.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.fakestore.dto.ProductRequestDto;
import com.hcl.fakestore.entity.Product;
import com.hcl.fakestore.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void cleanDb() {
        productRepository.deleteAll();
    }

    @Test
    void createProduct_validInput_returns201() throws Exception {
        ProductRequestDto request = new ProductRequestDto(
                "Mechanical Keyboard",
                79.99,
                "Compact mechanical keyboard with tactile switches",
                "electronics",
                "https://example.com/keyboard.jpg"
        );

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Mechanical Keyboard"))
                .andExpect(jsonPath("$.price").value(79.99));
    }

    @Test
    void createProduct_invalidInput_returns400WithValidationErrors() throws Exception {
        ProductRequestDto request = new ProductRequestDto(
                "",
                -10.0,
                "Hi",
                "",
                "not-a-valid-url"
        );

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.price").exists())
                .andExpect(jsonPath("$.validationErrors.description").exists())
                .andExpect(jsonPath("$.validationErrors.category").exists())
                .andExpect(jsonPath("$.validationErrors.image").exists());
    }

    @Test
    void getAllAndPaginatedAndSortedProducts_workCorrectly() throws Exception {
        productRepository.save(new Product(null, "Beta Item", 30.0, "Second item description", "books", "https://example.com/b.jpg"));
        productRepository.save(new Product(null, "Alpha Item", 10.0, "First item description", "books", "https://example.com/a.jpg"));
        productRepository.save(new Product(null, "Gamma Item", 20.0, "Third item description", "books", "https://example.com/c.jpg"));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].title").value("Alpha Item"))
                .andExpect(jsonPath("$.content[1].title").value("Gamma Item"))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void getProductById_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/products/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product not found with id: 9999"));
    }

    @Test
    void updateProduct_existingAndMissing() throws Exception {
        Product saved = productRepository.save(new Product(
                null, "Old Title", 15.0, "Old product description", "home", "https://example.com/old.jpg"));

        ProductRequestDto update = new ProductRequestDto(
                "New Title", 25.0, "Updated product description", "home", "https://example.com/new.jpg");

        mockMvc.perform(put("/api/products/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"))
                .andExpect(jsonPath("$.price").value(25.0));

        mockMvc.perform(put("/api/products/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteProduct_existingAndMissing() throws Exception {
        Product saved = productRepository.save(new Product(
                null, "Temp Item", 5.0, "Item to delete soon", "misc", "https://example.com/tmp.jpg"));

        mockMvc.perform(delete("/api/products/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/products/{id}", saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidJsonAndInvalidPageParams_return400() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/products").param("page", "-1").param("size", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.page").exists());
    }
}
