package com.hackerrank.productapi.application.validation.product;

import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.CreateProductCommand;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.validation.Validator;
import javafx.util.converter.BigDecimalStringConverter;

import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.INVALID_PRICE_FORMAT;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_PRICE_REQUIRED;

public class BigDecimalParseValidator implements Validator<CreateProductCommand> {

    @Override
    public ApplicationException checkViolations(CreateProductCommand cmd) {
        try {
            if (cmd.getPrice() == null) {
                return new ApplicationException(PRODUCT_PRICE_REQUIRED, ExceptionType.DOMAIN);
            }
            new BigDecimalStringConverter().fromString(cmd.getPrice());
        } catch (NumberFormatException e) {
            return new ApplicationException(INVALID_PRICE_FORMAT, ExceptionType.DOMAIN);
        }

        return null;
    }
}
