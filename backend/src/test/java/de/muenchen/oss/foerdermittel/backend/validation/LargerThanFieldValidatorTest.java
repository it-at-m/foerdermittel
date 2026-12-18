package de.muenchen.oss.foerdermittel.backend.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidationException;
import jakarta.validation.ValidatorFactory;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LargerThanFieldValidatorTest {
    @ParameterizedTest
    @MethodSource("comparisons")
    void givenValues_thenCompareWithOptionalEquality(final String field, final Number reference, final Number value, final boolean expected)
            throws NoSuchFieldException {
        assertEquals(expected, validate(new Numbers(reference, value, value), field));
    }

    static Stream<Arguments> comparisons() {
        return Stream.of(
                Arguments.of("inclusive", 10, 9, false),
                Arguments.of("inclusive", 10, 10, true),
                Arguments.of("inclusive", 10, 11, true),
                Arguments.of("strict", 10, 9, false),
                Arguments.of("strict", 10, 10, false),
                Arguments.of("strict", 10, 11, true),
                Arguments.of("inclusive", null, 10, true),
                Arguments.of("inclusive", 10, null, true),
                Arguments.of("strict", null, null, true),
                Arguments.of("strict", new BigInteger("9007199254740992"), new BigInteger("9007199254740993"), true),
                Arguments.of("strict", new BigDecimal("1.0000000000000000001"), new BigDecimal("1.0000000000000000002"), true),
                Arguments.of("inclusive", 1L, new BigDecimal("1.00"), true),
                Arguments.of("strict", 1.5f, 1.6d, true));
    }

    @Test
    void givenPrimitiveAndInheritedFields_thenCompare() throws NoSuchFieldException {
        assertTrue(validate(new Child(10L, 11), "value"));
    }

    @Test
    void givenInvalidConfiguration_thenThrowValidationExceptionEvenWhenNull() {
        assertThrows(ValidationException.class, () -> validate(new Missing(null), "value"));
        assertThrows(ValidationException.class, () -> validate(new WrongReference(null, null), "value"));
        assertThrows(ValidationException.class, () -> validate(new WrongValue(null, null), "value"));
        assertThrows(ValidationException.class, () -> validate(new StaticReference(), "value"));
        assertThrows(ValidationException.class, () -> validate(new Numbers(1, Double.NaN, null), "inclusive"));
    }

    @Test
    void givenInvalidRelations_thenReportFieldsAndMessages() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            final Set<ConstraintViolation<Dto>> violations = factory.getValidator().validate(new Dto(10, 9, 10));
            assertEquals(2, violations.size());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("inclusive")
                    && v.getMessage().equals("The value must be greater than or equal to the referenced value.")));
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("strict")
                    && v.getMessage().equals("Must be larger")));
        }
    }

    private boolean validate(final Object bean, final String fieldName) throws NoSuchFieldException {
        final Field field = bean.getClass().getDeclaredField(fieldName);
        return LargerThanFieldValidator.isValid(bean, field, field.getAnnotation(LargerThanField.class));
    }

    private record Numbers(Number reference, @LargerThanField(field = "reference") Number inclusive,
            @LargerThanField(field = "reference", allowEqual = false) Number strict) {
    }

    @ValidateFieldRelations
    private record Dto(Integer reference, @LargerThanField(field = "reference") Integer inclusive,
            @LargerThanField(field = "reference", allowEqual = false, message = "Must be larger") Integer strict) {
    }

    private static class Parent {
        private final long reference;

        private Parent(final long reference) {
            this.reference = reference;
        }
    }

    private static class Child extends Parent {
        @LargerThanField(field = "reference")
        private final int value;

        private Child(final long reference, final int value) {
            super(reference);
            this.value = value;
        }
    }

    private record Missing(@LargerThanField(field = "missing") Integer value) {
    }

    private record WrongReference(String reference, @LargerThanField(field = "reference") Integer value) {
    }

    private record WrongValue(Integer reference, @LargerThanField(field = "reference") String value) {
    }

    private static class StaticReference {
        private static Integer reference;
        @LargerThanField(field = "reference")
        private Integer value;
    }
}
