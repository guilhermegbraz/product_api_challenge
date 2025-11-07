package com.hackerrank.productapi.domain.validation.product;

import com.hackerrank.productapi.application.port.in.CreateProductCommand;
import com.hackerrank.productapi.domain.validation.Validator;

import java.util.ArrayList;
import java.util.List;

public class RatingLimitValidator implements Validator<CreateProductCommand> {

    @Override
    public List<String> validate(CreateProductCommand cmd) {
        List<String> errors = new ArrayList<>();

        if (cmd.getRating() > 5.0) {
            errors.add("Rating must be between 0.0 and 5.0");
        }

        return errors;
    }
}
