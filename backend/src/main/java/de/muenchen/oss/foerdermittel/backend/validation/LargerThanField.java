package de.muenchen.oss.foerdermittel.backend.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Declares a relation between numeric fields on a type annotated with
/// [ValidateFieldRelations]. Null values are not compared. Floating-point
/// values must be finite. The fields may have different numeric types.
///
/// This is metadata, not a standalone Jakarta constraint. Validation groups
/// are configured on [ValidateFieldRelations]. Its message is interpolated
/// as a template of that class-level constraint, not of this annotation.
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LargerThanField {
    String message() default "The value must be greater than or equal to the referenced value.";

    String field();

    boolean allowEqual() default true;
}
