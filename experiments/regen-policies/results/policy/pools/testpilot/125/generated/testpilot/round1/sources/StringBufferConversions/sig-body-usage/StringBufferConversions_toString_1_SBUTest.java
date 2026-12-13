package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBufferConversions#toString(Object, Converter)}.
 */
public class StringBufferConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method under test should not invoke it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – normal, non‑null object
        StringBuilder sb = new StringBuilder("hello world");
        String result = StringBufferConversions.toString(sb, mockConverter);

        // Assert – the returned string matches the object's toString()
        assertEquals("hello world", result);
        // The converter must not have been used
        Mockito.verifyZeroInteractions(mockConverter);

        // Act – null input should safely return null (no exception)
        String nullResult = StringBufferConversions.toString(null, mockConverter);

        // Assert – null handling
        assertNull(nullResult);
        // Still no interaction with the converter
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
