package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class NumberConversions_floatToString_11_STest {

    @Test
    public void testFloatToString() {
        // Mock a Converter that will be used for non‑float inputs
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = Mockito.mock(Converter.class);
        // Define behavior: any Integer should be converted to its string representation
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(String.class))).thenReturn("42");
        Mockito.when(mockConverter.convert(Mockito.eq(3.14), Mockito.eq(String.class))).thenReturn("3.14");

        // 1. Direct Float handling – normal value
        assertEquals("1.23", NumberConversions.floatToString(1.23f, mockConverter));

        // 2. Direct Float handling – special values
        assertEquals("NaN", NumberConversions.floatToString(Float.NaN, mockConverter));
        assertEquals("Infinity", NumberConversions.floatToString(Float.POSITIVE_INFINITY, mockConverter));
        assertEquals("-Infinity", NumberConversions.floatToString(Float.NEGATIVE_INFINITY, mockConverter));

        // 3. Direct Double handling – should behave the same as Float for special values
        assertEquals("NaN", NumberConversions.floatToString(Double.NaN, mockConverter));
        assertEquals("Infinity", NumberConversions.floatToString(Double.POSITIVE_INFINITY, mockConverter));
        assertEquals("-Infinity", NumberConversions.floatToString(Double.NEGATIVE_INFINITY, mockConverter));

        // 4. Non‑float input – should delegate to the provided Converter
        assertEquals("42", NumberConversions.floatToString(42, mockConverter));
        assertEquals("3.14", NumberConversions.floatToString(3.14, mockConverter));

        // Verify that the mock was invoked exactly for the non‑float cases
        Mockito.verify(mockConverter).convert(42, String.class);
        Mockito.verify(mockConverter).convert(3.14, String.class);
        // No interaction for the Float/Double cases
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
