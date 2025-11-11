package com.hackerrank.productapi.application.validation.product;

import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.validation.Validator;
import lombok.extern.slf4j.Slf4j;

import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.INVALID_RATING_FORMAT;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_RATING_REQUIRED;

/**
 * Validator responsible for checking whether a product's rating field
 * is present when required and can be correctly parsed as a {@link Float}.
 *
 * <p>This class ensures that rating values provided in {@link ProductCommand}
 * are not missing when mandatory and conform to a valid numeric format.</p>
 *
 * <p>In case of validation failure, it returns an {@link ApplicationException}
 * with the appropriate domain error code and {@link ExceptionType}.</p>
 */
@Slf4j
public class RatingParseValidator implements Validator<ProductCommand> {

    /**
     * Validates that the product's rating is correctly formatted and present when required.
     *
     * @param cmd The product command object containing input data to be validated.
     * @return {@link ApplicationException} if validation fails, or {@code null} if validation passes.
     */
    @Override
    public ApplicationException checkViolations(ProductCommand cmd) {
        try {
            if (cmd.isRatingRequired() && cmd.getRating() == null) {
                log.warn("Validation failed: rating is required but missing for product command {}", cmd);
                return new ApplicationException(PRODUCT_RATING_REQUIRED, ExceptionType.DOMAIN_VALIDATION);
            }

            if (cmd.getRating() != null) {
                Float.parseFloat(cmd.getRating());
            }

        } catch (NumberFormatException e) {
            log.warn("Validation failed: invalid rating format '{}' for product command {}", cmd.getRating(), cmd);
            return new ApplicationException(INVALID_RATING_FORMAT, ExceptionType.DOMAIN_VALIDATION);
        }

        log.trace("Rating validation passed for product command {}", cmd);
        return null;
    }
}
