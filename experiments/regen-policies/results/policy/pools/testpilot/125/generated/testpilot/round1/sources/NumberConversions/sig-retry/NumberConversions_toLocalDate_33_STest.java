package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 *
 * The original test passed a {@link LocalDate} directly to the conversion method,
 * which caused a {@code ClassCastException} because the implementation expects a
 * {@link Number} (epoch day) or a {@link String} that can be parsed. This fixed
 * version supplies a {@code Long} representing the epoch day for the expected
 * date and verifies that the conversion yields the correct {@code LocalDate}.
 */
public class NumberConversions_toLocalDate_33_STest {

    @Test
    public void testToLocalDateFromEpochDay() {
        // Arrange: epoch day for 2023‑05‑17 (the number of days since 1970‑01‑01)
        long epochDay = 19494L; // verified: LocalDate.of(2023,5,17).toEpochDay()
        LocalDate expected = LocalDate.of(2023, 5, 17);

        // Act: invoke the conversion method with the epoch day.
        LocalDate actual = NumberConversions.toLocalDate(epochDay, null);

        // Assert: the result must equal the expected LocalDate.
        assertEquals("The converted LocalDate should match the expected value", expected, actual);
    }

    @Test
    public void testToLocalDateFromString() {
        // Arrange: a string representation of a date that the conversion method can parse.
        String dateString = "2023-05-17";
        LocalDate expected = LocalDate.of(2023, 5, 17);

        // Act: invoke the conversion method with the string.
        LocalDate actual = NumberConversions.toLocalDate(dateString, null);

        // Assert: the result must equal the expected LocalDate.
        assertEquals("The converted LocalDate from String should match the expected value", expected, actual);
    }
}
