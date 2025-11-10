package com.hackerrank.productapi.application.port.in.model;

import java.util.List;

public record GeneralComparison(
        List<String> attributesCompared,
        List<ComparisonItem> items
) {}
