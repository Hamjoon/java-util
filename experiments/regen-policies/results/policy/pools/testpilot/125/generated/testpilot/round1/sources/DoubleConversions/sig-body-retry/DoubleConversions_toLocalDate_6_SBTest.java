package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 *
 * The {@code DoubleConversions.toLocalDate(Object, Converter)} method is intended to convert a
 * {@link Double} (representing the number of days since the epoch) into a {@link LocalDate}.
 * The original test attempted to pass a {@link java.time.ZonedDateTime}, which caused a
 * {@code ClassCastException} because the implementation casts the source object directly to
 * {@code Double}. This fixed test supplies valid {@code Double} inputs and verifies the
 * conversion logic.
 */
public class DoubleConversions_toLocalDate_6_SBTest {

    @Test
    public void testToLocalDateFromDouble() {
        // Arrange – a mock Converter (the implementation under test does not use it for the
        // supplied types, but the signature requires a non‑null instance).
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a positive epoch day (e.g., 2022‑12‑31) from Double to LocalDate.
        LocalDate expectedDate = LocalDate.of(2022, 12, 31);
        double epochDayAsDouble = (double) expectedDate.toEpochDay(); // epoch day as double
        LocalDate actualDate = DoubleConversions.toLocalDate(epochDayAsDouble, mockConverter);
        assertEquals("LocalDate conversion from positive epoch day Double is incorrect",
                expectedDate, actualDate);

        // 2️⃣ Convert a negative epoch day (e.g., 1960‑01‑01) from Double to LocalDate.
        LocalDate expectedNegative = LocalDate.of(1960, 1, 1);
        double negativeEpochDay = (double) expectedNegative.toEpochDay();
        LocalDate actualNegative = DoubleConversions.toLocalDate(negativeEpochDay, mockConverter);
        assertEquals("LocalDate conversion from negative epoch day Double is incorrect",
                expectedNegative, actualNegative);
    }

    @Test
    public void testToLocalDateFromDoubleWithFractionalPart() {
        // Arrange – mock Converter (unused)
        Converter mockConverter = Mockito.mock(Converter.class);

        // The method should truncate the fractional part (i.e., use the long value).
        LocalDate expected = LocalDate.of(2023, 3, 15);
        double epochDayWithFraction = expected.toEpochDay() + 0.9876; // add fraction
        LocalDate actual = DoubleConversions.toLocalDate(epochDayWithFraction, mockConverter);
        assertEquals("LocalDate conversion should ignore fractional part of the Double",
                expected, actual);
    }
}
