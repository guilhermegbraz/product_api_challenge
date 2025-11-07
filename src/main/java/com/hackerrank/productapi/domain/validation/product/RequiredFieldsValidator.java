package com.hackerrank.productapi.domain.validation.product;

import com.hackerrank.productapi.application.port.in.CreateProductCommand;
import com.hackerrank.productapi.domain.validation.Validator;

import java.util.ArrayList;
import java.util.List;

public class RequiredFieldsValidator implements Validator<CreateProductCommand> {

    @Override
    public List<String> validate(CreateProductCommand cmd) {
        List<String> errors = new ArrayList<>();

        if (cmd.getName() == null || cmd.getName().isBlank()) {
            errors.add("Product name is required");
        }
        if (cmd.getDescription() == null || cmd.getDescription().isBlank()) {
            errors.add("Product description is required");
        }
        if (cmd.getPrice() == null) {
            errors.add("Product price is required");
        }

        return errors;
    }
}
