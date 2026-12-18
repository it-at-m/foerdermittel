package de.muenchen.oss.foerdermittel.backend.validation;

import java.lang.reflect.Field;

/// Evaluates [NotNullIfField] metadata for the field relations constraint.
public final class NotNullIfFieldValidator {

    private NotNullIfFieldValidator() {
    }

    public static boolean isValid(final Object bean, final Field field, final NotNullIfField annotation) {
        final FieldAccess.FieldValues<Object> values = FieldAccess.read(bean, field, annotation.field());
        return values.reference() == null || values.value() != null;
    }
}
