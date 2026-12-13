package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateConversions#toInstant(Object, Converter)}.
 */
public class LocalDateConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known LocalDate (date only)
        LocalDate localDate = LocalDate.of(2021, 1, 2);
        // The conversion is defined to treat the date as the start of the day in UTC.
        Instant expected = localDate.atStartOfDay(ZoneOffset.UTC).toInstant();

        // Act: convert the LocalDate to an Instant using the method under test.
        // The converter argument is not needed for a LocalDate input, so we pass null.
        Instant actual = LocalDateConversions.toInstant(localDate, null);

        // Assert: the returned Instant matches the expected value.
        assertEquals("The Instant produced by toInstant should match the start of day UTC for the given LocalDate",
                     expected, actual);
    }
}
