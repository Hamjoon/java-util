package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tests for {@link BigDecimalConversions#toLocalDate(Object, Object)}.
 *
 * The original test attempted to pass a {@link java.time.ZonedDateTime}
 * which caused a {@code ClassCastException} because the conversion logic
 * expects a {@link java.math.BigDecimal} representing the epoch day.
 *
 * This fixed version supplies a proper {@code BigDecimal} value derived
 * from the expected {@code LocalDate}'s epoch day.
 */
public class BigDecimalConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: create a known LocalDate and a BigDecimal that represents its epoch day
        LocalDate expected = LocalDate.of(2021, 5, 17);
        BigDecimal source = BigDecimal.valueOf(expected.toEpochDay());

        // Act: invoke the method under test with the BigDecimal as the source object
        LocalDate actual = BigDecimalConversions.toLocalDate(source, null);

        // Assert: the returned LocalDate should match the original date
        assertEquals("The converted LocalDate should be equal to the expected date",
                     expected, actual);
    }
}
