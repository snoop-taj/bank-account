package com.financial.bank.account.service.validation;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import com.financial.bank.account.service.exception.BankAccountApiWebResponseException;
import lombok.NonNull;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.internal.metadata.descriptor.ConstraintDescriptorImpl;
import org.hibernate.validator.internal.metadata.location.ConstraintLocation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

/**
 * Validates request payload using JSR 380 annotations.
 */
@Component
public class RequestPayloadValidator {
    public static final String INVALID_REQUEST_PAYLOAD = "Request payload is invalid and could not be decoded.";
    public static final String EMPTY_REQUEST_PAYLOAD = "Request payload cannot be empty.";
    private final Validator validator;

    @Autowired
    public RequestPayloadValidator(final Validator validator) {
        this.validator = validator;
    }

    /**
     * Extracts the request payload, ensures it is not empty, validates the payload using JSR 380 annotations.
     */
    public <T> Mono<T> requestToSingle(final @NonNull ServerRequest request, final @NonNull Class<T> clazz) {
        return request.bodyToMono(clazz)
                .onErrorMap(ServerWebInputException.class,
                        e -> new BankAccountApiWebResponseException(HttpStatus.BAD_REQUEST, INVALID_REQUEST_PAYLOAD, e))
                .single()
                .onErrorMap(NoSuchElementException.class,
                        e -> new BankAccountApiWebResponseException(HttpStatus.BAD_REQUEST, EMPTY_REQUEST_PAYLOAD, e))
                .doOnNext(this::validate);
    }

    private void validate(final Object o) {
        var errors = validator.validate(o);

        if (!errors.isEmpty()) {
            throw new BankAccountApiWebResponseException(HttpStatus.BAD_REQUEST, StringUtils.capitalize(errors.stream()
                    .sorted(Comparator.comparing(ConstraintViolation::getMessage))
                    .map(this::getConstraintViolationString)
                    .collect(Collectors.joining(", "))));
        }
    }

    private String getConstraintViolationString(final ConstraintViolation<Object> violation) {
        var violationDescriptor = violation.getConstraintDescriptor();

        if (violationDescriptor instanceof ConstraintDescriptorImpl constraint
                && constraint.getConstraintLocationKind().equals(ConstraintLocation.ConstraintLocationKind.FIELD)) {
            return String.format("field \"%s\" %s", violation.getPropertyPath(), violation.getMessage());
        }

        return violation.getMessage();
    }

}
