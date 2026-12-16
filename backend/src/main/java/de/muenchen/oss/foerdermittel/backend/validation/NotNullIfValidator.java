package de.muenchen.oss.foerdermittel.backend.validation;

import java.lang.reflect.Field;

/// Evaluates [NotNullIf] metadata for the field relations constraint.
public class NotNullIfValidator {

    boolean isValid(final Object bean, final Field field, final NotNullIf annotation) {
        final FieldAccess.FieldValues<Object> values = FieldAccess.read(bean, field, annotation.field());
        return values.reference() == null || values.value() != null;
    }
}
