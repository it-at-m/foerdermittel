package de.muenchen.oss.foerdermittel.backend.validation;

import java.lang.reflect.Field;

/// Evaluates [LargerThanField] metadata for the field relations constraint.
public final class LargerThanFieldValidator {
    private LargerThanFieldValidator() {
    }

    public static boolean isValid(final Object bean, final Field field, final LargerThanField annotation) {
        final Integer comparison = FieldAccess.compareNumbers(bean, field, annotation.field());
        return comparison == null || (annotation.allowEqual() ? comparison >= 0 : comparison > 0);
    }
}
