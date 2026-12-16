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
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class FieldRelationsValidatorTest {
    private static final LocalDate DATE = LocalDate.of(2026, 1, 10);
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void validatesRecordDatesAndReportsEachField() {
        final Set<ConstraintViolation<DateDto>> violations = validator.validate(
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
    void acceptsLaterEqualAndNullDatesAccordingToConfiguration() {
        assertTrue(validator.validate(new DateDto(DATE, DATE, DATE.plusDays(1))).isEmpty());
        assertTrue(validator.validate(new DateDto(null, DATE, DATE)).isEmpty());
        assertTrue(validator.validate(new DateDto(DATE, null, null)).isEmpty());
        assertTrue(validator.validate(new DateDto(DATE, DATE.plusDays(1), DATE.plusDays(1))).isEmpty());
    }

    @Test
    void validatesBeforeDatesAndReportsEachFieldWithItsOwnMessage() {
        final Set<ConstraintViolation<BeforeDto>> violations = validator.validate(
                new BeforeDto(DATE, DATE.plusDays(1), DATE));

        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("start")
                && violation.getMessage().equals("The date must be on or before the referenced date.")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("strictStart")
                && violation.getMessage().equals("Must be strictly earlier")));
    }

    @Test
    void acceptsEarlierEqualAndNullBeforeDatesAccordingToConfiguration() {
        assertTrue(validator.validate(new BeforeDto(DATE, DATE, DATE.minusDays(1))).isEmpty());
        assertTrue(validator.validate(new BeforeDto(null, DATE, DATE)).isEmpty());
        assertTrue(validator.validate(new BeforeDto(DATE, null, null)).isEmpty());
        assertTrue(validator.validate(new BeforeDto(DATE, DATE.minusDays(1), DATE.minusDays(1))).isEmpty());
    }

    @Test
    void appliesBeforeAndAfterRelationsTogether() {
        final Set<ConstraintViolation<MixedDto>> violations = validator.validate(
                new MixedDto(DATE, DATE.minusDays(1), DATE.plusDays(1)));
        assertEquals(2, violations.size());
        assertEquals(Set.of("after", "before"), violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet()));
    }

    @Test
    void appliesBothAnnotationsOnTheSameField() {
        final Set<ConstraintViolation<BoundedDto>> violations = validator.validate(
                new BoundedDto(DATE.plusDays(1), DATE.minusDays(1), DATE));
        assertEquals(2, violations.size());
        assertEquals(Set.of("After lower", "Before upper"), violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet()));
        assertTrue(violations.stream().allMatch(violation -> violation.getPropertyPath().toString().equals("value")));
    }

    @Test
    void rejectsInvalidBeforeReferencesEvenWhenValuesAreNull() {
        assertThrows(ValidationException.class, () -> validator.validate(new MissingBeforeReference(null)));
        assertThrows(ValidationException.class, () -> validator.validate(new WrongBeforeReference(null, null)));
        assertThrows(ValidationException.class, () -> validator.validate(new WrongBeforeAnnotatedField(null, null)));
    }

    @Test
    void supportsBeforeRelationsInInheritedFieldsAndNestedBeans() {
        final Set<ConstraintViolation<BeforeChildDto>> inherited = validator.validate(new BeforeChildDto(DATE, DATE.plusDays(1)));
        assertEquals(1, inherited.size());
        assertEquals("before", inherited.iterator().next().getPropertyPath().toString());

        final Set<ConstraintViolation<BeforeWrapper>> nested = validator.validate(
                new BeforeWrapper(new BeforeDto(DATE, DATE.plusDays(1), DATE.minusDays(1))));
        assertEquals(1, nested.size());
        assertEquals("dates.start", nested.iterator().next().getPropertyPath().toString());
    }

    @Test
    void supportsInheritedPrivateFields() {
        final Set<ConstraintViolation<ChildDto>> violations = validator.validate(new ChildDto(DATE, DATE.minusDays(1)));
        assertEquals(1, violations.size());
        assertEquals("end", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void supportsCascadedValidationAndNestedPropertyPaths() {
        final Set<ConstraintViolation<Wrapper>> violations = validator.validate(
                new Wrapper(new DateDto(DATE, DATE.minusDays(1), DATE.plusDays(1))));
        assertEquals(1, violations.size());
        assertEquals("dates.end", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void classConstraintControlsValidationGroups() {
        final GroupedDto dto = new GroupedDto(DATE, DATE.minusDays(1));
        assertTrue(validator.validate(dto).isEmpty());
        assertEquals(1, validator.validate(dto, Extended.class).size());
    }

    @Test
    void rejectsMissingOrIncorrectlyTypedFieldsEvenWhenValuesAreNull() {
        assertThrows(ValidationException.class, () -> validator.validate(new MissingReference(null)));
        assertThrows(ValidationException.class, () -> validator.validate(new WrongReference(null, null)));
        assertThrows(ValidationException.class, () -> validator.validate(new WrongAnnotatedField(null, null)));
    }

    @ValidateFieldRelations
    private record DateDto(LocalDate start,
            @DateAfterField(field = "start") LocalDate end,
            @DateAfterField(field = "start", allowEqual = false, message = "Must be strictly later") LocalDate strictEnd) {
    }

    @ValidateFieldRelations
    private record BeforeDto(LocalDate end,
            @DateBeforeField(field = "end") LocalDate start,
            @DateBeforeField(field = "end", allowEqual = false, message = "Must be strictly earlier") LocalDate strictStart) {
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

    private interface Extended {
    }

    @ValidateFieldRelations(groups = Extended.class)
    private record GroupedDto(LocalDate start, @DateAfterField(field = "start") LocalDate end) {
    }

    @ValidateFieldRelations
    private record MissingReference(@DateAfterField(field = "missing") LocalDate end) {
    }

    @ValidateFieldRelations
    private record WrongReference(String start, @DateAfterField(field = "start") LocalDate end) {
    }

    @ValidateFieldRelations
    private record WrongAnnotatedField(LocalDate start, @DateAfterField(field = "start") String end) {
    }

    @ValidateFieldRelations
    private record MissingBeforeReference(@DateBeforeField(field = "missing") LocalDate start) {
    }

    @ValidateFieldRelations
    private record WrongBeforeReference(String end, @DateBeforeField(field = "end") LocalDate start) {
    }

    @ValidateFieldRelations
    private record WrongBeforeAnnotatedField(LocalDate end, @DateBeforeField(field = "end") String start) {
    }
}
