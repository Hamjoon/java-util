package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;

/**
 * Fixed unit test for {@link NumberConversions#toYear(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} directly to {@code toYear},
 * which caused a {@code ClassCastException} because the implementation expects a
 * {@code Number} (or a {@code Year}) when no {@link Converter} is supplied.
 *
 * This version:
 *   1. Tests conversion from an {@code Integer} (the supported direct path).
 *   2. Verifies that an existing {@code Year} instance is returned unchanged.
 *   3. Uses a mocked {@link Converter} to handle a custom conversion (e.g., from {@code String}).
 */
public class NumberConversions_toYear_37_STest {

    @Test
    public void testToYear_FromInteger() {
        // Direct conversion from an Integer (supported path)
        Year fromInt = NumberConversions.toYear(2022, null);
        assertEquals(Year.of(2022), fromInt);
    }

    @Test
    public void testToYear_FromExistingYear() {
        // When the source object is already a Year, the same instance should be returned
        Year original = Year.of(2024);
        Year fromYear = NumberConversions.toYear(original, null);
        assertSame("The same Year instance should be returned when the source is already a Year",
                   original, fromYear);
    }

    @Test
    public void testToYear_WithCustomConverter() {
        // Using a mock Converter to handle a custom conversion path (e.g., from String)
        Converter mockConverter = Mockito.mock(Converter.class);
        String customInput = "1999";
        Year expected = Year.of(1999);

        // Define the mock behaviour
        Mockito.when(mockConverter.convert(customInput, Year.class)).thenReturn(expected);

        // Invoke the method under test
        Year fromCustom = NumberConversions.toYear(customInput, mockConverter);

        // Verify the result and interaction
        assertEquals("The mock converter should produce the expected Year", expected, fromCustom);
        Mockito.verify(mockConverter).convert(customInput, Year.class);
    }
}
