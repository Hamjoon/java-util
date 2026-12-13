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
 * The original test attempted to pass {@link Integer} and {@link String} values directly to
 * {@code YearConversions.toFloat}.  The implementation of {@code toFloat} casts the supplied
 * object to {@link Year} before performing the conversion, which results in a
 * {@code ClassCastException} for non‑Year inputs.  The fixed test therefore verifies the
 * supported {@link Year} conversion and the expected failure for unsupported types.
 */
public class YearConversions_toFloat_7_STest {

    @Test
    public void testToFloatWithYear() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // Act – convert a java.time.Year instance
        Year year = Year.of(1999);
        float result = YearConversions.toFloat(year, converter);

        // Assert – the float value should match the year value
        assertEquals(1999f, result, 0.0f);
    }

    @Test
    public void testToFloatUnsupportedTypeThrowsException() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – passing an unsupported type should raise IllegalArgumentException
        try {
            YearConversions.toFloat(new Object(), converter);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
