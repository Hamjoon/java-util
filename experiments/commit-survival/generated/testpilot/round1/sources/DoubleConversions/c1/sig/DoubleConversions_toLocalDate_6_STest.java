package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 */
public class DoubleConversions_toLocalDate_6_STest {

    @Test
    public void testToLocalDate() {
        // 18506 days after 1970‑01‑01 is 2020‑09‑01
        Double epochDays = 18506.0;
        LocalDate expected = LocalDate.of(2020, 9, 1);

        // Direct conversion with a null Converter (the method does not require it for Double inputs)
        LocalDate result = DoubleConversions.toLocalDate(epochDays, null);
        assertEquals("Conversion of whole‑number Double should yield the correct LocalDate", expected, result);

        // Fractional part should be ignored (truncated) – typical behaviour for epoch‑day conversion
        Double epochDaysWithFraction = 18506.7;
        LocalDate resultWithFraction = DoubleConversions.toLocalDate(epochDaysWithFraction, null);
        assertEquals("Fractional part of Double should be truncated when converting to LocalDate",
                     expected, resultWithFraction);
    }
}
