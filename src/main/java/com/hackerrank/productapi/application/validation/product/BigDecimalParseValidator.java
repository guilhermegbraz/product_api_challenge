package com.hackerrank.productapi.application.validation.product;

import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.validation.Validator;
import javafx.util.converter.BigDecimalStringConverter;
import lombok.extern.slf4j.Slf4j;

import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.INVALID_PRICE_FORMAT;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_PRICE_REQUIRED;

/**
 * Validator responsible for checking whether a product cmd price field
 * is present when required and can be correctly parsed into a {@link java.math.BigDecimal}.
 *
 * <p>This class ensures that price-related data adheres to domain constraints before
 * being processed in the business layer. It performs both null-check and format validation.</p>
 *
 * <p>In case of validation failure, it returns an {@link ApplicationException}
 * with the appropriate error code and exception type.</p>
 */
@Slf4j
public class BigDecimalParseValidator implements Validator<ProductCommand> {

    /**
     * Validates that the product's price is correctly formatted and present when required.
     *
     * @param cmd The product command object containing input data to be validated.
     * @return {@link ApplicationException} if validation fails, or {@code null} if validation passes.
     */
    @Override
    public ApplicationException checkViolations(ProductCommand cmd) {
        try {
            if (cmd.isPriceRequired() && cmd.getPrice() == null) {
                log.warn("Validation failed: price is required but missing for product command {}", cmd);
                return new ApplicationException(PRODUCT_PRICE_REQUIRED, ExceptionType.DOMAIN_VALIDATION);
            }

            if (cmd.getPrice() != null) {
                new BigDecimalStringConverter().fromString(cmd.getPrice());
            }

        } catch (NumberFormatException e) {
            log.warn("Validation failed: invalid price format '{}' for product command {}", cmd.getPrice(), cmd);
            return new ApplicationException(INVALID_PRICE_FORMAT, ExceptionType.DOMAIN_VALIDATION);
        }

        log.trace("Price validation passed for product command {}", cmd);
        return null;
    }
}
