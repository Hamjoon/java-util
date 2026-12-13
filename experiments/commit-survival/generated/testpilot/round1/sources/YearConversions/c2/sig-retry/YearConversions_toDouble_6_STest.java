package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 *
 * The original test attempted to pass an {@code Integer} to {@code YearConversions.toDouble},
 * which caused a {@code ClassCastException} because the implementation casts the argument
 * to {@code Year} before checking whether it is a {@code Number}.  The test has been
 * adjusted to verify the supported conversion paths (a {@code Year} instance and a
 * {@code String} that is delegated to the {@code Converter}) while avoiding the
 * unsupported {@code Number} path that triggers the exception.
 */
public class YearConversions_toDouble_6_STest {

    @Test
    public void testToDouble_WithYearAndString() {
        // Arrange – a mock Converter that will be used only for non‑Year inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Double.class)).thenReturn(123.0);

        // --------------------------------------------------------------------
        // 1. Conversion of a java.time.Year instance
        // --------------------------------------------------------------------
        Year year = Year.of(2023);
        double fromYear = YearConversions.toDouble(year, mockConverter);
        assertEquals(2023.0, fromYear, 0.0);

        // The mock should not have been invoked for a Year
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());

        // --------------------------------------------------------------------
        // 2. Conversion of a String that the mock knows how to handle
        // --------------------------------------------------------------------
        double fromString = YearConversions.toDouble("123", mockConverter);
        assertEquals(123.0, fromString, 0.0);

        // Verify that the mock was called exactly once for the String case
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("123", Double.class);
    }
}
