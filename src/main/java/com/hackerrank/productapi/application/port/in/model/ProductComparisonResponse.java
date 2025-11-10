package com.hackerrank.productapi.application.port.in.model;

import com.hackerrank.productapi.domain.model.Product;

import java.util.List;

public record ProductComparisonResponse(
        List<Product> comparedProducts,
        GeneralComparison attributesComparison,
        GeneralComparison specificationsComparison
) {}

