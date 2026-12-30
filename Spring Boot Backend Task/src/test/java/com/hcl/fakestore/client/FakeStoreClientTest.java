package com.hcl.fakestore.client;

import com.hcl.fakestore.dto.FakeStoreProductDto;
import com.hcl.fakestore.exception.ExternalApiException;
import com.hcl.fakestore.exception.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class FakeStoreClientTest {

    private MockRestServiceServer mockServer;
    private FakeStoreClient fakeStoreClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://fakestoreapi.com");
        mockServer = MockRestServiceServer.bindTo(builder).build();
        fakeStoreClient = new FakeStoreClient(builder.build());
    }

    @Test
    void fetchAllProducts_returnsProducts() {
        String body = """
                [
                  {
                    "id": 1,
                    "title": "Backpack",
                    "price": 109.95,
                    "description": "Everyday laptop backpack",
                    "category": "men's clothing",
                    "image": "https://fakestoreapi.com/img/1.jpg",
                    "rating": {"rate": 3.9, "count": 120}
                  }
                ]
                """;
        mockServer.expect(requestTo("https://fakestoreapi.com/products"))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        List<FakeStoreProductDto> products = fakeStoreClient.fetchAllProducts();

        assertThat(products).hasSize(1);
        assertThat(products.get(0).getTitle()).isEqualTo("Backpack");
        assertThat(products.get(0).getRating().getRate()).isEqualTo(3.9);
        mockServer.verify();
    }

    @Test
    void fetchProductById_emptyResponse_throwsNotFound() {
        mockServer.expect(requestTo("https://fakestoreapi.com/products/9999"))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> fakeStoreClient.fetchProductById(9999L))
                .isInstanceOf(ProductNotFoundException.class);
        mockServer.verify();
    }

    @Test
    void fetchProductById_http404_throwsNotFound() {
        mockServer.expect(requestTo("https://fakestoreapi.com/products/999"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> fakeStoreClient.fetchProductById(999L))
                .isInstanceOf(ProductNotFoundException.class);
        mockServer.verify();
    }

    @Test
    void fetchCategories_returnsCategoryList() {
        mockServer.expect(requestTo("https://fakestoreapi.com/products/categories"))
                .andRespond(withSuccess("[\"electronics\",\"jewelery\"]", MediaType.APPLICATION_JSON));

        List<String> categories = fakeStoreClient.fetchCategories();

        assertThat(categories).containsExactly("electronics", "jewelery");
        mockServer.verify();
    }

    @Test
    void fetchProductsByCategory_returnsMatchingProducts() {
        String body = """
                [
                  {
                    "id": 9,
                    "title": "SSD Drive",
                    "price": 64.0,
                    "description": "Fast portable SSD",
                    "category": "electronics",
                    "image": "https://fakestoreapi.com/img/9.jpg"
                  }
                ]
                """;
        mockServer.expect(requestTo("https://fakestoreapi.com/products/category/electronics"))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        List<FakeStoreProductDto> products = fakeStoreClient.fetchProductsByCategory("electronics");

        assertThat(products).hasSize(1);
        assertThat(products.get(0).getCategory()).isEqualTo("electronics");
        mockServer.verify();
    }

    @Test
    void fetchAllProducts_serverError_throwsExternalApiException() {
        mockServer.expect(requestTo("https://fakestoreapi.com/products"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> fakeStoreClient.fetchAllProducts())
                .isInstanceOf(ExternalApiException.class)
                .extracting(ex -> ((ExternalApiException) ex).getStatus())
                .isEqualTo(HttpStatus.BAD_GATEWAY);
        mockServer.verify();
    }
}
