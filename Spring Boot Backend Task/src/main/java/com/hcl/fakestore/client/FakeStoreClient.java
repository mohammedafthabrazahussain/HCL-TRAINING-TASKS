package com.hcl.fakestore.client;

import com.hcl.fakestore.dto.FakeStoreProductDto;
import com.hcl.fakestore.exception.ExternalApiException;
import com.hcl.fakestore.exception.ProductNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Collections;
import java.util.List;

@Component
public class FakeStoreClient {

    private static final Logger log = LoggerFactory.getLogger(FakeStoreClient.class);

    private final RestClient restClient;

    public FakeStoreClient(@Qualifier("fakeStoreRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public List<FakeStoreProductDto> fetchAllProducts() {
        log.info("Fetching all products from FakeStore API");
        try {
            List<FakeStoreProductDto> products = restClient.get()
                    .uri("/products")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return products != null ? products : Collections.emptyList();
        } catch (RestClientResponseException ex) {
            throw handleHttpError("fetch all products", ex);
        } catch (ResourceAccessException ex) {
            throw handleNetworkError("fetch all products", ex);
        } catch (Exception ex) {
            throw new ExternalApiException(
                    "Failed to fetch products from FakeStore API", HttpStatus.BAD_GATEWAY, ex);
        }
    }

    public FakeStoreProductDto fetchProductById(Long id) {
        log.info("Fetching product {} from FakeStore API", id);
        try {
            FakeStoreProductDto product = restClient.get()
                    .uri("/products/{id}", id)
                    .retrieve()
                    .body(FakeStoreProductDto.class);
            if (product == null || product.getId() == null) {
                throw new ProductNotFoundException("FakeStore product not found with id: " + id);
            }
            return product;
        } catch (ProductNotFoundException ex) {
            throw ex;
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ProductNotFoundException("FakeStore product not found with id: " + id);
            }
            throw handleHttpError("fetch product " + id, ex);
        } catch (ResourceAccessException ex) {
            throw handleNetworkError("fetch product " + id, ex);
        } catch (Exception ex) {
            throw new ExternalApiException(
                    "Failed to fetch product from FakeStore API", HttpStatus.BAD_GATEWAY, ex);
        }
    }

    public List<String> fetchCategories() {
        log.info("Fetching categories from FakeStore API");
        try {
            List<String> categories = restClient.get()
                    .uri("/products/categories")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return categories != null ? categories : Collections.emptyList();
        } catch (RestClientResponseException ex) {
            throw handleHttpError("fetch categories", ex);
        } catch (ResourceAccessException ex) {
            throw handleNetworkError("fetch categories", ex);
        } catch (Exception ex) {
            throw new ExternalApiException(
                    "Failed to fetch categories from FakeStore API", HttpStatus.BAD_GATEWAY, ex);
        }
    }

    public List<FakeStoreProductDto> fetchProductsByCategory(String category) {
        log.info("Fetching products for category '{}' from FakeStore API", category);
        try {
            List<FakeStoreProductDto> products = restClient.get()
                    .uri("/products/category/{category}", category)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return products != null ? products : Collections.emptyList();
        } catch (RestClientResponseException ex) {
            throw handleHttpError("fetch products for category " + category, ex);
        } catch (ResourceAccessException ex) {
            throw handleNetworkError("fetch products for category " + category, ex);
        } catch (Exception ex) {
            throw new ExternalApiException(
                    "Failed to fetch products by category from FakeStore API", HttpStatus.BAD_GATEWAY, ex);
        }
    }

    private ExternalApiException handleHttpError(String action, RestClientResponseException ex) {
        log.error("FakeStore API returned HTTP {} while trying to {}", ex.getStatusCode().value(), action);
        return new ExternalApiException(
                "FakeStore API error while trying to " + action + " (HTTP " + ex.getStatusCode().value() + ")",
                HttpStatus.BAD_GATEWAY,
                ex
        );
    }

    private ExternalApiException handleNetworkError(String action, ResourceAccessException ex) {
        log.error("Unable to reach FakeStore API while trying to {}: {}", action, ex.getMessage());
        return new ExternalApiException(
                "FakeStore API is currently unavailable while trying to " + action,
                HttpStatus.SERVICE_UNAVAILABLE,
                ex
        );
    }
}
