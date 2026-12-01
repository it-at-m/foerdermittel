package de.muenchen.oss.foerdermittel.backend.istkosten;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class IstkostenPrimaryKeyTest {

    @Nested
    class Deserialize {

        @Test
        void givenCorrectString_thenReturnIstkostenPrimaryKey() {
            final String pn = "1124101";
            final String jahr = "2026";
            final String monat = "10";
            final String id = pn + "-" + jahr + "-" + monat;

            final IstkostenPrimaryKey result = IstkostenPrimaryKey.deserialize(id);

            assertThat(result).isNotNull();
            assertThat(result.getProjnr()).isEqualTo(pn);
            assertThat(result.getJahr()).isEqualTo(new BigDecimal(jahr));
            assertThat(result.getMonat()).isEqualTo(new BigDecimal(monat));
        }

        @Test
        void givenWrongString_thenThrowError() {
            final String invalidId = "invalid-id";

            final IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> IstkostenPrimaryKey.deserialize(invalidId)
            );

            assertEquals("Ungültige ID: " + invalidId, exception.getMessage());
        }

    }

    @Nested
    class Serialize {

        @Test
        void givenCorrectIstkostenPrimaryKey_thenReturnString() {
            final String pn = "1124101";
            final BigDecimal jahr = new BigDecimal(2026);
            final BigDecimal monat = new BigDecimal(10);
            final IstkostenPrimaryKey id = new IstkostenPrimaryKey(pn, jahr, monat);

            final String result = IstkostenPrimaryKey.serialize(id);
            final String expectedResult = pn + "-" + jahr.toPlainString() + "-" + monat.toPlainString();

            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(expectedResult);
        }

        @Test
        void givenWrongIstkostenPrimaryKey_thenThrowError() {
            final IstkostenPrimaryKey key = new IstkostenPrimaryKey(
                    "123",
                    null,
                    null
            );

            final IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> IstkostenPrimaryKey.serialize(key)
            );

            assertEquals("Jahr darf nicht null sein", exception.getMessage());
        }

    }

}
