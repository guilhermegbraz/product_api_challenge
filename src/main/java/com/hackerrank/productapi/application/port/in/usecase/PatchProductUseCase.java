package com.hackerrank.productapi.application.port.in.usecase;

import com.hackerrank.productapi.application.port.in.model.PatchProductCommand;
import com.hackerrank.productapi.domain.model.Product;

public interface PatchProductUseCase {
    Product patchProduct(String id, PatchProductCommand command);
}
