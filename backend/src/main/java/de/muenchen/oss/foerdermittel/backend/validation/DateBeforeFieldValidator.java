package de.muenchen.oss.foerdermittel.backend.validation;

import java.lang.reflect.Field;
import java.time.LocalDate;

/// Evaluates [DateBeforeField] metadata for the field relations constraint.
public final class DateBeforeFieldValidator {

    private DateBeforeFieldValidator() {
    }

    public static boolean isValid(final Object bean, final Field dateField, final DateBeforeField annotation) {
        final FieldAccess.FieldValues<LocalDate> dates = FieldAccess.read(bean, dateField, annotation.field(), LocalDate.class);
        return dates.value() == null || dates.reference() == null
                || (annotation.allowEqual() ? !dates.value().isAfter(dates.reference()) : dates.value().isBefore(dates.reference()));
    }
}
