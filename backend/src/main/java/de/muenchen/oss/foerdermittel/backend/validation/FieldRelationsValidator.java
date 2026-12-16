package de.muenchen.oss.foerdermittel.backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;

/// Applies field relation metadata and reports violations on the annotated fields.
@SuppressWarnings({ "PMD.CognitiveComplexity", "PMD.CyclomaticComplexity", "PMD.NPathComplexity" })
public class FieldRelationsValidator implements ConstraintValidator<ValidateFieldRelations, Object> {

    @Override
    public boolean isValid(final Object bean, final ConstraintValidatorContext context) {
        if (bean == null) {
            return true;
        }

        boolean valid = true;
        for (Class<?> type = bean.getClass(); type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                final DateAfterField after = field.getAnnotation(DateAfterField.class);
                if (after != null && !DateAfterFieldValidator.isValid(bean, field, after)) {
                    if (valid) {
                        context.disableDefaultConstraintViolation();
                    }
                    addViolation(context, field, after.message());
                    valid = false;
                }
                final DateBeforeField before = field.getAnnotation(DateBeforeField.class);
                if (before != null && !DateBeforeFieldValidator.isValid(bean, field, before)) {
                    if (valid) {
                        context.disableDefaultConstraintViolation();
                    }
                    addViolation(context, field, before.message());
                    valid = false;
                }
                final NotNullIfField notNullIfField = field.getAnnotation(NotNullIfField.class);
                if (notNullIfField != null && !NotNullIfFieldValidator.isValid(bean, field, notNullIfField)) {
                    if (valid) {
                        context.disableDefaultConstraintViolation();
                    }
                    addViolation(context, field, notNullIfField.message());
                    valid = false;
                }
                final LargerThanField larger = field.getAnnotation(LargerThanField.class);
                if (larger != null && !LargerThanFieldValidator.isValid(bean, field, larger)) {
                    if (valid) {
                        context.disableDefaultConstraintViolation();
                    }
                    addViolation(context, field, larger.message());
                    valid = false;
                }
                final SmallerThanField smaller = field.getAnnotation(SmallerThanField.class);
                if (smaller != null && !SmallerThanFieldValidator.isValid(bean, field, smaller)) {
                    if (valid) {
                        context.disableDefaultConstraintViolation();
                    }
                    addViolation(context, field, smaller.message());
                    valid = false;
                }
            }
        }
        return valid;
    }

    private static void addViolation(final ConstraintValidatorContext context, final Field field, final String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field.getName())
                .addConstraintViolation();
    }
}
