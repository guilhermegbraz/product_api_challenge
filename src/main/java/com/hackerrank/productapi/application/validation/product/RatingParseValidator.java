package com.hackerrank.productapi.application.validation.product;

import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.CreateProductCommand;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.validation.Validator;

import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.INVALID_RATING_FORMAT;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_RATING_REQUIRED;

public class RatingParseValidator implements Validator<ProductCommand> {

    @Override
    public ApplicationException checkViolations(ProductCommand cmd) {
        try {
            if (cmd.isRatingRequired() && cmd.getRating() == null) {
                throw new ApplicationException(PRODUCT_RATING_REQUIRED, ExceptionType.DOMAIN);
            }
            if (cmd.getRating() != null)
                Float.parseFloat(cmd.getRating());
        } catch (NumberFormatException e) {
            return new ApplicationException(INVALID_RATING_FORMAT, ExceptionType.DOMAIN);
        }
        return null;
    }
}
