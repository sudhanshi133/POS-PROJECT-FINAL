package com.increff.pos.helpers.util;

import java.util.Set;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import com.increff.pos.helpers.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ValidationUtil {
    private static final Logger logger = LoggerFactory.getLogger(ValidationUtil.class);

    public static <T> void validate(T form) throws ApiException {
        logger.debug("Starting bean validation for object: {}", form.getClass().getSimpleName());
        
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<T>> violations = validator.validate(form);
        
        for (ConstraintViolation<T> violation : violations) {
            throw new ApiException(violation.getMessage());
        }
    }
}









