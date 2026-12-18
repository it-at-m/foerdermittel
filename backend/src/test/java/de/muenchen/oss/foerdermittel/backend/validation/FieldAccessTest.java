package de.muenchen.oss.foerdermittel.backend.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Test;

class FieldAccessTest {

    @Test
    void givenDeclaredAndInheritedFields_thenFindNearestDeclaration() {
        assertEquals(Child.class, FieldAccess.findField(Child.class, "shared").getDeclaringClass());
        assertEquals(Parent.class, FieldAccess.findField(Child.class, "inherited").getDeclaringClass());
    }

    @Test
    void givenMissingField_thenThrowValidationException() {
        final ValidationException exception = assertThrows(ValidationException.class,
                () -> FieldAccess.findField(Child.class, "missing"));
        assertEquals("Cannot find field 'missing' on " + Child.class.getName(), exception.getMessage());
    }

    @Test
    void givenBoxedAndPrimitiveFields_thenReadValues() throws NoSuchFieldException {
        final NumericFields bean = new NumericFields(5, 3);
        final FieldAccess.FieldValues<Integer> values = FieldAccess.read(
                bean, NumericFields.class.getDeclaredField("boxed"), "primitive", Integer.class);

        assertEquals(5, values.value());
        assertEquals(3, values.reference());
    }

    @Test
    void givenNullFields_thenReadNullValues() throws NoSuchFieldException {
        final FieldAccess.FieldValues<String> values = FieldAccess.read(
                new Child(), Child.class.getDeclaredField("shared"), "inherited", String.class);

        assertNull(values.value());
        assertNull(values.reference());
    }

    @Test
    void givenWrongTypesAndStaticFieldsWithNullValues_thenThrowValidationException() {
        final Child bean = new Child();
        assertThrows(ValidationException.class, () -> FieldAccess.read(
                bean, Child.class.getDeclaredField("shared"), "number", String.class));
        assertThrows(ValidationException.class, () -> FieldAccess.read(
                bean, Child.class.getDeclaredField("number"), "shared", String.class));
        assertThrows(ValidationException.class, () -> FieldAccess.read(
                bean, Child.class.getDeclaredField("shared"), "staticField", String.class));
    }

    @Test
    void givenPrimitiveExpectedType_thenThrowIllegalArgumentException() {
        final NumericFields bean = new NumericFields(5, 3);
        assertThrows(IllegalArgumentException.class, () -> FieldAccess.read(
                bean, NumericFields.class.getDeclaredField("primitive"), "boxed", int.class));
    }

    private static class Parent {
        private String inherited;
        private String shared;
    }

    private static class Child extends Parent {
        private String shared;
        private Integer number;
        private static String staticField;
    }

    private record NumericFields(Integer boxed, int primitive) {
    }
}
