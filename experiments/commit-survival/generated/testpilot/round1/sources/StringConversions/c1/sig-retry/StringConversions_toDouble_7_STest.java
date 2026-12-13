package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StringConversions_toDouble_7_STest {

    // A simple custom class to exercise the Converter fallback path
    private static class CustomObj { }

    @Test
    public void testToDouble() {
        // 1. Direct conversion from a numeric String
        Double fromString = StringConversions.toDouble("123.456", null);
        assertThat("String numeric conversion failed", fromString, closeTo(123.456, 0.000001));

        // 2. Direct conversion from a numeric String representing an integer
        Double fromIntegerString = StringConversions.toDouble("7", null);
        assertThat("Integer‑as‑String conversion failed", fromIntegerString, closeTo(7.0, 0.000001));

        // 3. Null input should yield null (no NPE)
        Double fromNull = StringConversions.toDouble(null, null);
        assertNull("Null input should return null", fromNull);

        // 4. Use a mocked Converter for a type that StringConversions does not handle directly
        Converter mockConverter = mock(Converter.class);
        CustomObj custom = new CustomObj();
        when(mockConverter.convert(custom, Double.class)).thenReturn(42.0);

        Double fromCustom = StringConversions.toDouble(custom, mockConverter);
        assertThat("Converter fallback conversion failed", fromCustom, closeTo(42.0, 0.000001));

        // Verify that the mock was indeed called once with the expected arguments
        verify(mockConverter, times(1)).convert(custom, Double.class);
    }
}
