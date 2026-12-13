package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class Converter_addConversion_5_SDTest {

    @Test
    public void testAddConversion() {
        // Arrange – create a fresh Converter instance
        Converter converter = new Converter();

        // First conversion: String -> Integer, returns 42
        @SuppressWarnings("unchecked")
        Convert<String, Integer> firstConvert = mock(Convert.class);
        when(firstConvert.convert(eq("answer"), eq(Integer.class))).thenReturn(42);

        // Act – add the first conversion
        Convert<?, ?> priorFirst = converter.addConversion(String.class, Integer.class, firstConvert);

        // Assert – there was no prior conversion
        assertNull("Prior conversion should be null on first add", priorFirst);

        // Use the newly added conversion
        Object result1 = converter.convert("answer", Integer.class);
        assertEquals("Converter should return the value from firstConvert", 42, result1);
        verify(firstConvert, times(1)).convert(eq("answer"), eq(Integer.class));

        // Second conversion: String -> Integer, returns 7 (replaces the first)
        @SuppressWarnings("unchecked")
        Convert<String, Integer> secondConvert = mock(Convert.class);
        when(secondConvert.convert(eq("answer"), eq(Integer.class))).thenReturn(7);

        // Act – add the second conversion for the same source/target
        Convert<?, ?> priorSecond = converter.addConversion(String.class, Integer.class, secondConvert);

        // Assert – the prior conversion returned should be the first one we added
        assertSame("Prior conversion should be the firstConvert instance", firstConvert, priorSecond);

        // The new conversion should now be used
        Object result2 = converter.convert("answer", Integer.class);
        assertEquals("Converter should return the value from secondConvert after replacement", 7, result2);
        verify(secondConvert, times(1)).convert(eq("answer"), eq(Integer.class));

        // Ensure the first conversion is no longer invoked
        verifyNoMoreInteractions(firstConvert);
    }
}
