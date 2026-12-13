package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.*;

public class BigDecimalConversions_toLocalDate_5_STest {

    /**
     * Verifies that {@link BigDecimalConversions#toLocalDate(Object, Converter)} correctly
     * converts a {@link BigDecimal} that represents an epoch‑day count into the expected
     * {@link LocalDate}. The method is designed to accept a {@link BigDecimal} (or a
     * {@link Number}) – passing a {@link LocalDate} directly results in a
     * {@code ClassCastException}, which is why the original test failed.
     */
    @Test
    public void testToLocalDateFromBigDecimal() {
        // Expected date
        LocalDate expected = LocalDate.of(2022, 3, 14);

        // Convert the expected date to its epoch‑day representation and wrap it in a BigDecimal
        long epochDay = expected.toEpochDay();               // days since 1970‑01‑01
        BigDecimal fromBigDecimal = BigDecimal.valueOf(epochDay);

        // Perform the conversion
        LocalDate result = BigDecimalConversions.toLocalDate(fromBigDecimal, (Converter) null);

        // Verify the conversion result matches the expected LocalDate
        assertEquals("BigDecimal epoch‑day should be converted to the correct LocalDate",
                     expected, result);
    }

    /**
     * Ensures that passing {@code null} to the conversion method returns {@code null}
     * rather than throwing an exception.
     */
    @Test
    public void testToLocalDateFromNull() {
        assertNull("Converting null should return null",
                   BigDecimalConversions.toLocalDate(null, (Converter) null));
    }
}
