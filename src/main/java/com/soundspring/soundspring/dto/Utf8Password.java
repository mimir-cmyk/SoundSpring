package com.soundspring.soundspring.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = Utf8PasswordValidator.class)
public @interface Utf8Password {
    String message() default "{user.passwordBytes}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
