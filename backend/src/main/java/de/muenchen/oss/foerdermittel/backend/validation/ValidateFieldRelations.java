package de.muenchen.oss.foerdermittel.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Validates supported field relation annotations on this type and its superclasses.
/// This class-level constraint runs when the bean is validated, not when only an
/// individual property is validated using `validateProperty` or `validateValue`.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FieldRelationsValidator.class)
public @interface ValidateFieldRelations {
    String message() default "Invalid field relation.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
