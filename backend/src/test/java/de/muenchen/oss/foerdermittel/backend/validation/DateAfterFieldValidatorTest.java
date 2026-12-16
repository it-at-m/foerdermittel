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
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DateAfterFieldValidatorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 1, 10);
    private static ValidatorFactory factory;
    private static Validator beanValidator;
    private final DateAfterFieldValidator validator = new DateAfterFieldValidator();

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
                Arguments.of("inclusive", DATE, DATE.minusDays(1), false),
                Arguments.of("inclusive", DATE, DATE, true),
                Arguments.of("inclusive", DATE, DATE.plusDays(1), true),
                Arguments.of("strict", DATE, DATE.minusDays(1), false),
                Arguments.of("strict", DATE, DATE, false),
                Arguments.of("strict", DATE, DATE.plusDays(1), true),
                Arguments.of("inclusive", null, DATE, true),
                Arguments.of("inclusive", DATE, null, true),
                Arguments.of("inclusive", null, null, true),
                Arguments.of("strict", null, DATE, true),
                Arguments.of("strict", DATE, null, true),
                Arguments.of("strict", null, null, true));
    }

    @Test
    void givenInheritedPrivateReference_thenValidateDate() throws NoSuchFieldException {
        assertTrue(validate(new Child(DATE, DATE.plusDays(1)), "value"));
    }

    @Test
    void givenInvalidConfigurationAndNullValues_thenThrowValidationException() {
        assertThrows(ValidationException.class, () -> validate(new MissingReference(null), "value"));
        assertThrows(ValidationException.class, () -> validate(new WrongReference(null, null), "value"));
        assertThrows(ValidationException.class, () -> validate(new WrongValue(null, null), "value"));
        assertThrows(ValidationException.class, () -> validate(new StaticReference(), "value"));
    }

    @Test
    void givenInvalidRecordDates_thenReportEachField() {
        final Set<ConstraintViolation<DateDto>> violations = beanValidator.validate(
                new DateDto(DATE, DATE.minusDays(1), DATE));

        assertEquals(2, violations.size());
        assertEquals(Set.of("end", "strictEnd"), violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet()));
        assertTrue(violations.stream().anyMatch(violation -> violation.getMessage().equals("Must be strictly later")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getMessage()
                .equals("The date must be on or after the referenced date.")));
    }

    @Test
    void givenInvalidBeforeAndAfterRelations_thenReportBothFields() {
        final Set<ConstraintViolation<MixedDto>> violations = beanValidator.validate(
                new MixedDto(DATE, DATE.minusDays(1), DATE.plusDays(1)));
        assertEquals(2, violations.size());
        assertEquals(Set.of("after", "before"), violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet()));
    }

    @Test
    void givenBothAnnotationsOnInvalidField_thenReportBothViolations() {
        final Set<ConstraintViolation<BoundedDto>> violations = beanValidator.validate(
                new BoundedDto(DATE.plusDays(1), DATE.minusDays(1), DATE));
        assertEquals(2, violations.size());
        assertEquals(Set.of("After lower", "Before upper"), violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet()));
        assertTrue(violations.stream().allMatch(violation -> violation.getPropertyPath().toString().equals("value")));
    }

    @Test
    void givenInvalidInheritedPrivateField_thenReportViolation() {
        final Set<ConstraintViolation<ChildDto>> violations = beanValidator.validate(new ChildDto(DATE, DATE.minusDays(1)));
        assertEquals(1, violations.size());
        assertEquals("end", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void givenInvalidNestedDates_thenReportNestedPropertyPath() {
        final Set<ConstraintViolation<Wrapper>> violations = beanValidator.validate(
                new Wrapper(new DateDto(DATE, DATE.minusDays(1), DATE.plusDays(1))));
        assertEquals(1, violations.size());
        assertEquals("dates.end", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void givenClassConstraintWithValidationGroup_thenValidateOnlyThatGroup() {
        final GroupedDto dto = new GroupedDto(DATE, DATE.minusDays(1));
        assertTrue(beanValidator.validate(dto).isEmpty());
        assertEquals(1, beanValidator.validate(dto, Extended.class).size());
    }

    private boolean validate(final Object bean, final String fieldName) throws NoSuchFieldException {
        final Field field = bean.getClass().getDeclaredField(fieldName);
        return validator.isValid(bean, field, field.getAnnotation(DateAfterField.class));
    }

    private record Dates(LocalDate reference,
            @DateAfterField(field = "reference") LocalDate inclusive,
            @DateAfterField(field = "reference", allowEqual = false) LocalDate strict) {
    }

    @ValidateFieldRelations
    private record DateDto(LocalDate start,
            @DateAfterField(field = "start") LocalDate end,
            @DateAfterField(field = "start", allowEqual = false, message = "Must be strictly later") LocalDate strictEnd) {
    }

    @ValidateFieldRelations
    private record MixedDto(LocalDate reference,
            @DateAfterField(field = "reference") LocalDate after,
            @DateBeforeField(field = "reference") LocalDate before) {
    }

    @ValidateFieldRelations
    private record BoundedDto(LocalDate lower, LocalDate upper,
            @DateAfterField(field = "lower", message = "After lower") @DateBeforeField(field = "upper", message = "Before upper") LocalDate value) {
    }

    private static class ParentDto {
        private final LocalDate start;

        private ParentDto(final LocalDate start) {
            this.start = start;
        }
    }

    @ValidateFieldRelations
    private static class ChildDto extends ParentDto {
        @DateAfterField(field = "start")
        private final LocalDate end;

        private ChildDto(final LocalDate start, final LocalDate end) {
            super(start);
            this.end = end;
        }
    }

    private record Wrapper(@Valid DateDto dates) {
    }

    private interface Extended {
    }

    @ValidateFieldRelations(groups = Extended.class)
    private record GroupedDto(LocalDate start, @DateAfterField(field = "start") LocalDate end) {
    }

    private static class Parent {
        private final LocalDate reference;

        private Parent(final LocalDate reference) {
            this.reference = reference;
        }
    }

    private static class Child extends Parent {
        @DateAfterField(field = "reference")
        private final LocalDate value;

        private Child(final LocalDate reference, final LocalDate value) {
            super(reference);
            this.value = value;
        }
    }

    private record MissingReference(@DateAfterField(field = "missing") LocalDate value) {
    }

    private record WrongReference(String reference, @DateAfterField(field = "reference") LocalDate value) {
    }

    private record WrongValue(LocalDate reference, @DateAfterField(field = "reference") String value) {
    }

    private static class StaticReference {
        private static LocalDate reference;
        @DateAfterField(field = "reference")
        private LocalDate value;
    }
}
