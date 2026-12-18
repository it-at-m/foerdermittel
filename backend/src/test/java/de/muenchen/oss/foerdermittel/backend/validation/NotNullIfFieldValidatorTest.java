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
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class NotNullIfFieldValidatorTest {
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
    void givenReferenceAndValueCombinations_thenRejectOnlyNullValueWithNonNullReference() {
        assertTrue(validator.validate(new ConditionalDto(null, null)).isEmpty());
        assertTrue(validator.validate(new ConditionalDto(null, "value")).isEmpty());
        assertTrue(validator.validate(new ConditionalDto(1, "value")).isEmpty());

        final Set<ConstraintViolation<ConditionalDto>> violations = validator.validate(new ConditionalDto(1, null));
        assertEquals(1, violations.size());
        final ConstraintViolation<ConditionalDto> violation = violations.iterator().next();
        assertEquals("value", violation.getPropertyPath().toString());
        assertEquals("{jakarta.validation.constraints.NotNull.message}", violation.getMessageTemplate());
        assertEquals(validator.validate(new StandardNotNull(null)).iterator().next().getMessage(), violation.getMessage());
    }

    @Test
    void givenDifferentFieldTypesWithNullValues_thenReportEachCustomMessage() {
        final Set<ConstraintViolation<MultipleDto>> violations = validator.validate(new MultipleDto(DATE, null, null));
        assertEquals(2, violations.size());
        assertEquals(Set.of("name", "count"), violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet()));
        assertEquals(Set.of("Name required", "Count required"), violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet()));
    }

    @Test
    void givenPrimitiveReferenceAndValue_thenRejectOnlyNullValue() {
        final Set<ConstraintViolation<PrimitiveDto>> violations = validator.validate(new PrimitiveDto(0, null, 0));
        assertEquals(1, violations.size());
        assertEquals("value", violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void givenInvalidInheritedAndNestedFields_thenReportPropertyPaths() {
        final Set<ConstraintViolation<ChildDto>> inherited = validator.validate(new ChildDto("reference", null));
        assertEquals(1, inherited.size());
        assertEquals("value", inherited.iterator().next().getPropertyPath().toString());

        final Set<ConstraintViolation<Wrapper>> nested = validator.validate(new Wrapper(new ConditionalDto(1, null)));
        assertEquals(1, nested.size());
        assertEquals("nested.value", nested.iterator().next().getPropertyPath().toString());
    }

    @Test
    void givenInvalidDateAndNotNullRelations_thenReportBothFields() {
        final Set<ConstraintViolation<CombinedDto>> violations = validator.validate(
                new CombinedDto(DATE, DATE.minusDays(1), null));
        assertEquals(Set.of("end", "description"), violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet()));
    }

    @Test
    void givenClassConstraintWithValidationGroup_thenValidateOnlyThatGroup() {
        final GroupedDto dto = new GroupedDto("reference", null);
        assertTrue(validator.validate(dto).isEmpty());
        assertEquals(1, validator.validate(dto, Extended.class).size());
    }

    @Test
    void givenMissingAndStaticFields_thenThrowValidationException() {
        assertThrows(ValidationException.class, () -> validator.validate(new MissingReference("present")));
        assertThrows(ValidationException.class, () -> validator.validate(new StaticReference()));
        assertThrows(ValidationException.class, () -> validator.validate(new StaticAnnotatedField()));
    }

    @ValidateFieldRelations
    private record ConditionalDto(Integer reference, @NotNullIfField(field = "reference") String value) {
    }

    private record StandardNotNull(@NotNull String value) {
    }

    @ValidateFieldRelations
    private record MultipleDto(LocalDate reference,
            @NotNullIfField(field = "reference", message = "Name required") String name,
            @NotNullIfField(field = "reference", message = "Count required") Integer count) {
    }

    @ValidateFieldRelations
    private record PrimitiveDto(int reference, @NotNullIfField(field = "reference") String value,
            @NotNullIfField(field = "reference") int primitiveValue) {
    }

    private static class ParentDto {
        private final String reference;

        private ParentDto(final String reference) {
            this.reference = reference;
        }
    }

    @ValidateFieldRelations
    private static class ChildDto extends ParentDto {
        @NotNullIfField(field = "reference")
        private final Integer value;

        private ChildDto(final String reference, final Integer value) {
            super(reference);
            this.value = value;
        }
    }

    private record Wrapper(@Valid ConditionalDto nested) {
    }

    @ValidateFieldRelations
    private record CombinedDto(LocalDate start, @DateAfterField(field = "start") LocalDate end,
            @NotNullIfField(field = "start") String description) {
    }

    private interface Extended {
    }

    @ValidateFieldRelations(groups = Extended.class)
    private record GroupedDto(String reference, @NotNullIfField(field = "reference") String value) {
    }

    @ValidateFieldRelations
    private record MissingReference(@NotNullIfField(field = "missing") String value) {
    }

    @ValidateFieldRelations
    private static class StaticReference {
        private static String reference;
        @NotNullIfField(field = "reference")
        private String value;
    }

    @ValidateFieldRelations
    private static class StaticAnnotatedField {
        private String reference;
        @NotNullIfField(field = "reference")
        private static String value;
    }
}
