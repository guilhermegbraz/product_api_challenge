package com.hackerrank.productapi.application.validation.product;

import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.validation.Validator;
import javafx.util.converter.BigDecimalStringConverter;

import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.INVALID_PRICE_FORMAT;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_PRICE_REQUIRED;

public class BigDecimalParseValidator implements Validator<ProductCommand> {

    @Override
    public ApplicationException checkViolations(ProductCommand cmd) {
        try {
            if (cmd.isPriceRequired() && cmd.getPrice() == null)
                return new ApplicationException(PRODUCT_PRICE_REQUIRED, ExceptionType.DOMAIN_VALIDATION);

            if (cmd.getPrice() != null)
                new BigDecimalStringConverter().fromString(cmd.getPrice());
        } catch (NumberFormatException e) {
            return new ApplicationException(INVALID_PRICE_FORMAT, ExceptionType.DOMAIN_VALIDATION);
        }

        return null;
    }
}
