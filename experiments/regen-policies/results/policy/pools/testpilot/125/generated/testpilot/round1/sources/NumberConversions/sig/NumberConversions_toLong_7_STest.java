package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLong(Object, Converter)}.
 */
public class NumberConversions_toLong_7_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1) When the source object is a Number the method should return the
        //    primitive long value without delegating to the Converter.
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        long fromNumber = NumberConversions.toLong(Integer.valueOf(7), converter);
        assertEquals("Conversion of a Number should use its longValue()", 7L, fromNumber);
        // No interaction with the mock Converter is expected.
        Mockito.verifyZeroInteractions(converter);

        // -----------------------------------------------------------------
        // 2) When the source object is not a Number (e.g., a String) the
        //    method should delegate to the supplied Converter.
        // -----------------------------------------------------------------
        Mockito.reset(converter);
        Mockito.when(converter.convert(Long.class, "12345")).thenReturn(12345L);

        long fromString = NumberConversions.toLong("12345", converter);
        assertEquals("Conversion of a String should be delegated to the Converter", 12345L, fromString);
        // Verify that the Converter was invoked exactly once with the expected arguments.
        Mockito.verify(converter, Mockito.times(1)).convert(Long.class, "12345");
    }
}
