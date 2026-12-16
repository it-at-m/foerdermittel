package de.muenchen.oss.foerdermittel.backend.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Requires this field to be non-null when the referenced field is non-null.
/// The containing type must be annotated with [ValidateFieldRelations].
///
/// This is metadata, not a standalone Jakarta constraint. Validation groups
/// are configured on [ValidateFieldRelations]. Its message is interpolated
/// as a template of that class-level constraint, not of this annotation.
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NotNullIfField {
    String message() default "{jakarta.validation.constraints.NotNull.message}";

    String field();
}
