package de.muenchen.oss.foerdermittel.backend.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.ValidationException;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DateBeforeFieldValidatorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 1, 10);
    private static ValidatorFactory factory;
    private static Validator beanValidator;
    private final DateBeforeFieldValidator validator = new DateBeforeFieldValidator();

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        beanValidator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @ParameterizedTest
    @MethodSource("dateComparisons")
    void givenDatesAndComparisonMode_thenReturnExpectedValidity(
            final String fieldName, final LocalDate reference, final LocalDate value, final boolean expected)
            throws NoSuchFieldException {
        assertEquals(expected, validate(new Dates(reference, value, value), fieldName));
    }

    static Stream<Arguments> dateComparisons() {
        return Stream.of(
                Arguments.of("inclusive", DATE, DATE.minusDays(1), true),
                Arguments.of("inclusive", DATE, DATE, true),
                Arguments.of("inclusive", DATE, DATE.plusDays(1), false),
                Arguments.of("strict", DATE, DATE.minusDays(1), true),
                Arguments.of("strict", DATE, DATE, false),
                Arguments.of("strict", DATE, DATE.plusDays(1), false),
                Arguments.of("inclusive", null, DATE, true),
                Arguments.of("inclusive", DATE, null, true),
                Arguments.of("inclusive", null, null, true),
                Arguments.of("strict", null, DATE, true),
                Arguments.of("strict", DATE, null, true),
                Arguments.of("strict", null, null, true));
    }

    @Test
    void givenInheritedPrivateReference_thenValidateDate() throws NoSuchFieldException {
        assertTrue(validate(new Child(DATE, DATE.minusDays(1)), "value"));
    }

    @Test
    void givenInvalidConfigurationAndNullValues_thenThrowValidationException() {
        assertThrows(ValidationException.class, () -> validate(new MissingReference(null), "value"));
        assertThrows(ValidationException.class, () -> validate(new WrongReference(null, null), "value"));
        assertThrows(ValidationException.class, () -> validate(new WrongValue(null, null), "value"));
        assertThrows(ValidationException.class, () -> validate(new StaticReference(), "value"));
    }

    @Test
    void givenInvalidBeforeDates_thenReportEachFieldWithItsOwnMessage() {
        final Set<ConstraintViolation<BeforeDto>> violations = beanValidator.validate(
                new BeforeDto(DATE, DATE.plusDays(1), DATE));

        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("start")
                && violation.getMessage().equals("The date must be on or before the referenced date.")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("strictStart")
                && violation.getMessage().equals("Must be strictly earlier")));
    }

    @Test
    void givenInvalidInheritedAndNestedBeforeDates_thenReportPropertyPaths() {
        final Set<ConstraintViolation<BeforeChildDto>> inherited = beanValidator.validate(new BeforeChildDto(DATE, DATE.plusDays(1)));
        assertEquals(1, inherited.size());
        assertEquals("before", inherited.iterator().next().getPropertyPath().toString());

        final Set<ConstraintViolation<BeforeWrapper>> nested = beanValidator.validate(
                new BeforeWrapper(new BeforeDto(DATE, DATE.plusDays(1), DATE.minusDays(1))));
        assertEquals(1, nested.size());
        assertEquals("dates.start", nested.iterator().next().getPropertyPath().toString());
    }

    private boolean validate(final Object bean, final String fieldName) throws NoSuchFieldException {
        final Field field = bean.getClass().getDeclaredField(fieldName);
        return validator.isValid(bean, field, field.getAnnotation(DateBeforeField.class));
    }

    private record Dates(LocalDate reference,
            @DateBeforeField(field = "reference") LocalDate inclusive,
            @DateBeforeField(field = "reference", allowEqual = false) LocalDate strict) {
    }

    @ValidateFieldRelations
    private record BeforeDto(LocalDate end,
            @DateBeforeField(field = "end") LocalDate start,
            @DateBeforeField(field = "end", allowEqual = false, message = "Must be strictly earlier") LocalDate strictStart) {
    }

    private static class ParentDto {
        private final LocalDate start;

        private ParentDto(final LocalDate start) {
            this.start = start;
        }
    }

    @ValidateFieldRelations
    private static class BeforeChildDto extends ParentDto {
        @DateBeforeField(field = "start")
        private final LocalDate before;

        private BeforeChildDto(final LocalDate reference, final LocalDate start) {
            super(reference);
            this.before = start;
        }
    }

    private record BeforeWrapper(@Valid BeforeDto dates) {
    }

    private static class Parent {
        private final LocalDate reference;

        private Parent(final LocalDate reference) {
            this.reference = reference;
        }
    }

    private static class Child extends Parent {
        @DateBeforeField(field = "reference")
        private final LocalDate value;

        private Child(final LocalDate reference, final LocalDate value) {
            super(reference);
            this.value = value;
        }
    }

    private record MissingReference(@DateBeforeField(field = "missing") LocalDate value) {
    }

    private record WrongReference(String reference, @DateBeforeField(field = "reference") LocalDate value) {
    }

    private record WrongValue(LocalDate reference, @DateBeforeField(field = "reference") String value) {
    }

    private static class StaticReference {
        private static LocalDate reference;
        @DateBeforeField(field = "reference")
        private LocalDate value;
    }
}
