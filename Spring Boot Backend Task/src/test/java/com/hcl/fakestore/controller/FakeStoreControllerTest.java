package com.hcl.fakestore.controller;

import com.hcl.fakestore.dto.FakeStoreProductDto;
import com.hcl.fakestore.exception.ExternalApiException;
import com.hcl.fakestore.exception.ProductNotFoundException;
import com.hcl.fakestore.service.FakeStoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FakeStoreController.class)
class FakeStoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FakeStoreService fakeStoreService;

    @Test
    void getAllProducts_returns200() throws Exception {
        FakeStoreProductDto dto = new FakeStoreProductDto(
                1L, "Test Shirt", 19.99, "Cotton shirt", "clothing", "https://example.com/s.jpg", null);
        when(fakeStoreService.getAllProducts()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/fakestore/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Shirt"));
    }

    @Test
    void getProductById_notFound_returns404() throws Exception {
        when(fakeStoreService.getProductById(999L))
                .thenThrow(new ProductNotFoundException("FakeStore product not found with id: 999"));

        mockMvc.perform(get("/api/fakestore/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getCategories_externalFailure_returns503() throws Exception {
        when(fakeStoreService.getAllCategories())
                .thenThrow(new ExternalApiException("FakeStore API is currently unavailable", HttpStatus.SERVICE_UNAVAILABLE));

        mockMvc.perform(get("/api/fakestore/categories"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void getProductsByCategory_returns200() throws Exception {
        FakeStoreProductDto dto = new FakeStoreProductDto(
                2L, "USB Hub", 24.5, "4-port USB hub", "electronics", "https://example.com/hub.jpg", null);
        when(fakeStoreService.getProductsByCategory("electronics")).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/fakestore/products/category/electronics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("electronics"));
    }
}
