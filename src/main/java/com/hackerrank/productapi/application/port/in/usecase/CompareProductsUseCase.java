package com.hackerrank.productapi.application.port.in.usecase;

import com.hackerrank.productapi.application.port.in.model.ProductComparisonResponse;

import java.util.List;

public interface CompareProductsUseCase {
    public ProductComparisonResponse compareProducts(List<String> ids);
}
