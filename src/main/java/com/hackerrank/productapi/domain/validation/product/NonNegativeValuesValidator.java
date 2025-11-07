package com.hackerrank.productapi.domain.validation.product;

import com.hackerrank.productapi.application.port.in.CreateProductCommand;
import com.hackerrank.productapi.domain.validation.Validator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class NonNegativeValuesValidator implements Validator<CreateProductCommand> {

    @Override
    public List<String> validate(CreateProductCommand cmd) {
        List<String> errors = new ArrayList<>();

        if (cmd.getPrice() != null && cmd.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Price cannot be negative");
        }
        if (cmd.getRating() < 0) {
            errors.add("Rating cannot be negative");
        }

        return errors;
    }
}
