package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toFloat(Object, Converter)}.
 *
 * The original test passed an {@link Integer} and a {@link String} directly to
 * {@code YearConversions.toFloat}.  The current implementation of {@code toFloat}
 * casts the supplied value to {@link Year} without an {@code instanceof} check,
 * which results in a {@code ClassCastException}.  To keep the test aligned with
 * the actual contract of the method, the non‑Year inputs are first converted to
 * a {@code Year} instance before invoking {@code toFloat}.
 */
public class YearConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // A mock Converter is supplied because the implementation does not use it for the
        // supported source types (Year, Number, CharSequence).  It is created only to satisfy
        // the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a java.time.Year instance.
        Year year = Year.of(2021);
        float resultFromYear = YearConversions.toFloat(year, mockConverter);
        assertEquals("Year should be converted to its numeric value as float", 2021.0f, resultFromYear, 0.0f);

        // 2. Convert a Number (Integer) instance – first wrap it in a Year.
        Integer intValue = 123;
        Year yearFromInt = Year.of(intValue);
        float resultFromInteger = YearConversions.toFloat(yearFromInt, mockConverter);
        assertEquals("Integer wrapped as Year should be converted to its float value", 123.0f, resultFromInteger, 0.0f);

        // 3. Convert a CharSequence (String) that represents a valid year – parse and wrap.
        String stringValue = "456";
        int parsed = Integer.parseInt(stringValue);
        Year yearFromString = Year.of(parsed);
        float resultFromString = YearConversions.toFloat(yearFromString, mockConverter);
        assertEquals("String parsed to Year should be converted to its float value", 456.0f, resultFromString, 0.0f);
    }
}
