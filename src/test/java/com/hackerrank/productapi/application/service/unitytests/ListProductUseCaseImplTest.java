package com.hackerrank.productapi.application.service.unitytests;

import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.service.ListProductUseCaseImpl;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.testdata.ProductTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListProductUseCaseImplTest {

    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ListProductUseCaseImpl useCase;

    private List<Product> allProducts;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        allProducts = List.of(
                ProductTestData.createProduct1(),
                ProductTestData.createProduct2(),
                ProductTestData.createProductWithMaxRating(),
                ProductTestData.createExpensiveProduct()
        );
    }

    @Test
    @DisplayName("Should return paginated products when page and size are valid")
    void shouldReturnPaginatedProducts_whenPageAndSizeAreValid() {
        int page = 1;
        int size = 2;
        int offset = (page - 1) * size;
        List<Product> pageContent = allProducts.subList(0, 2);

        when(productRepository.listProducts(offset, size)).thenReturn(pageContent);
        when(productRepository.count()).thenReturn((long) allProducts.size());

        PaginatedResponse<Product> response = useCase.listProducts(page, size);

        assertThat(response.data()).hasSize(2);
        assertThat(response.totalCount()).isEqualTo(4);
        assertThat(response.page()).isEqualTo(page);
        assertThat(response.limit()).isEqualTo(size);

        assertThat(response.data())
                .usingRecursiveComparison()
                .isEqualTo(pageContent);

        verify(productRepository).listProducts(offset, size);
        verify(productRepository).count();
    }

    @Test
    @DisplayName("Should return all products when requested size is greater than total count")
    void shouldReturnAllProducts_whenSizeIsGreaterThanTotal() {
        int page = 1;
        int size = 10;
        int offset = (page - 1) * size;

        when(productRepository.listProducts(offset, size)).thenReturn(allProducts);
        when(productRepository.count()).thenReturn((long) allProducts.size());

        PaginatedResponse<Product> response = useCase.listProducts(page, size);

        assertThat(response.data()).hasSize(4);
        assertThat(response.totalCount()).isEqualTo(4);
        assertThat(response.size()).isEqualTo(4);
        assertThat(response.limit()).isEqualTo(10);

        assertThat(response.data())
                .usingRecursiveComparison()
                .isEqualTo(allProducts);
    }

    @Test
    @DisplayName("Should return an empty list when requested page does not exist")
    void shouldReturnEmptyList_whenPageDoesNotExist() {
        int page = 10;
        int size = 2;

        when(productRepository.listProducts(page, size)).thenReturn(List.of());
        when(productRepository.count()).thenReturn((long) allProducts.size());

        PaginatedResponse<Product> response = useCase.listProducts(page, size);

        assertThat(response.data()).isEmpty();
        assertThat(response.page()).isEqualTo(page);
        assertThat(response.totalCount()).isEqualTo(4);
    }

    @Test
    @DisplayName("Should handle empty repository correctly returning empty data and totalCount = 0")
    void shouldHandleEmptyRepository() {
        when(productRepository.listProducts(0, 10)).thenReturn(List.of());
        when(productRepository.count()).thenReturn(0L);

        PaginatedResponse<Product> response = useCase.listProducts(0, 10);

        assertThat(response.data()).isEmpty();
        assertThat(response.totalCount()).isZero();
        assertThat(response.page()).isZero();
        assertThat(response.limit()).isEqualTo(10);
    }
}