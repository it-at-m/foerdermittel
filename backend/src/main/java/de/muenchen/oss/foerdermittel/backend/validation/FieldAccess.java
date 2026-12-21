package de.muenchen.oss.foerdermittel.backend.validation;

import jakarta.validation.ValidationException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Map;

/// Reads and validates fields used by relation metadata.
final class FieldAccess {
    private static final Map<Class<?>, Class<?>> BOXED_TYPES = Map.of(
            boolean.class, Boolean.class, byte.class, Byte.class, short.class, Short.class,
            int.class, Integer.class, long.class, Long.class, float.class, Float.class,
            double.class, Double.class, char.class, Character.class);

    private FieldAccess() {
    }

    /// The expected type must be a reference type; primitive fields use their boxed type.
    /* default */ static <T> FieldValues<T> read(final Object bean, final Field field, final String referenceName, final Class<T> expectedType) {
        if (expectedType.isPrimitive()) {
            throw new IllegalArgumentException("Use the boxed type for primitive fields");
        }
        final Field referenceField = findField(field.getDeclaringClass(), referenceName);
        requireFieldType(field, expectedType);
        requireFieldType(referenceField, expectedType);
        return new FieldValues<>(readValue(bean, field, expectedType), readValue(bean, referenceField, expectedType));
    }

    /// Reads two instance fields without requiring them to have the same type.
    /* default */ static FieldValues<Object> read(final Object bean, final Field field, final String referenceName) {
        final Field referenceField = findField(field.getDeclaringClass(), referenceName);
        requireInstanceField(field);
        requireInstanceField(referenceField);
        return new FieldValues<>(readValue(bean, field, Object.class), readValue(bean, referenceField, Object.class));
    }

    /// Compares numeric fields without converting integral or decimal values to double.
    /* default */ static Integer compareNumbers(final Object bean, final Field field, final String referenceName) {
        final FieldValues<Number> values = read(bean, field, referenceName, Number.class);
        if (values.value() == null || values.reference() == null) {
            return null;
        }
        try {
            return new BigDecimal(values.value().toString()).compareTo(new BigDecimal(values.reference().toString()));
        } catch (NumberFormatException e) {
            throw new ValidationException("Numeric fields must contain finite decimal values", e);
        }
    }

    /* default */ static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // Look for inherited fields as well.
            }
        }
        throw new ValidationException("Cannot find field '" + name + "' on " + type.getName());
    }

    private static void requireFieldType(final Field field, final Class<?> expectedType) {
        final Class<?> fieldType = BOXED_TYPES.getOrDefault(field.getType(), field.getType());
        if (!expectedType.isAssignableFrom(fieldType) || Modifier.isStatic(field.getModifiers())) {
            throw new ValidationException("Field '" + field.getName() + "' on "
                    + field.getDeclaringClass().getName() + " must be an instance field of type " + expectedType.getSimpleName());
        }
    }

    private static void requireInstanceField(final Field field) {
        if (Modifier.isStatic(field.getModifiers())) {
            throw new ValidationException("Field '" + field.getName() + "' on "
                    + field.getDeclaringClass().getName() + " must be an instance field");
        }
    }

    private static <T> T readValue(final Object bean, final Field field, final Class<T> expectedType) {
        try {
            if (!field.canAccess(bean) && !field.trySetAccessible()) {
                throw new ValidationException("Cannot access field '" + field.getName() + "'");
            }
            return expectedType.cast(field.get(bean));
        } catch (IllegalAccessException | SecurityException e) {
            throw new ValidationException("Cannot access field '" + field.getName() + "'", e);
        }
    }

    /* default */ record FieldValues<T>(T value, T reference) {
    }
}
