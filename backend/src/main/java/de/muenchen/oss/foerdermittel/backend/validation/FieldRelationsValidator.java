package de.muenchen.oss.foerdermittel.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;

/// Applies field relation metadata and reports violations on the annotated fields.
public class FieldRelationsValidator implements ConstraintValidator<ValidateFieldRelations, Object> {

    private final DateAfterFieldValidator dateAfterFieldValidator = new DateAfterFieldValidator();
    private final DateBeforeFieldValidator dateBeforeFieldValidator = new DateBeforeFieldValidator();
    private final NotNullIfFieldValidator notNullIfFieldValidator = new NotNullIfFieldValidator();

    @Override
    public boolean isValid(final Object bean, final ConstraintValidatorContext context) {
        if (bean == null) {
            return true;
        }

        boolean valid = true;
        for (Class<?> type = bean.getClass(); type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                final DateAfterField after = field.getAnnotation(DateAfterField.class);
                if (after != null && !dateAfterFieldValidator.isValid(bean, field, after)) {
                    if (valid) {
                        context.disableDefaultConstraintViolation();
                    }
                    addViolation(context, field, after.message());
                    valid = false;
                }
                final DateBeforeField before = field.getAnnotation(DateBeforeField.class);
                if (before != null && !dateBeforeFieldValidator.isValid(bean, field, before)) {
                    if (valid) {
                        context.disableDefaultConstraintViolation();
                    }
                    addViolation(context, field, before.message());
                    valid = false;
                }
                final NotNullIfField notNullIfField = field.getAnnotation(NotNullIfField.class);
                if (notNullIfField != null && !notNullIfFieldValidator.isValid(bean, field, notNullIfField)) {
                    if (valid) {
                        context.disableDefaultConstraintViolation();
                    }
                    addViolation(context, field, notNullIfField.message());
                    valid = false;
                }
            }
        }
        return valid;
    }

    private void addViolation(final ConstraintValidatorContext context, final Field field, final String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field.getName())
                .addConstraintViolation();
    }
}
