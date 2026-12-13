package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link CharArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toStringBuffer_4_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange – a mock Converter that will be used only for non‑char inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer intValue = 42;
        StringBuffer intConverted = new StringBuffer("intConverted");
        Mockito.when(mockConverter.convert(eq(intValue), eq(StringBuffer.class))).thenReturn(intConverted);

        // Act & Assert – char[] should be converted directly, without invoking the Converter
        char[] chars = new char[] {'x', 'y', 'z'};
        StringBuffer fromCharArray = CharArrayConversions.toStringBuffer(chars, mockConverter);
        assertNotNull("Result should not be null for a char[] input", fromCharArray);
        assertEquals("xyz", fromCharArray.toString());

        // Act & Assert – null input should throw NullPointerException (as per current implementation)
        assertThrows("Null input must throw NPE", NullPointerException.class,
                () -> CharArrayConversions.toStringBuffer(null, mockConverter));

        // Act & Assert – non‑char input should be delegated to the Converter
        StringBuffer fromInteger = CharArrayConversions.toStringBuffer(intValue, mockConverter);
        assertSame("Converter result should be returned unchanged", intConverted, fromInteger);

        // Verify that the mock Converter was called exactly once for the Integer case
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(intValue), eq(StringBuffer.class));
        // No other interactions should have occurred (char[] conversion bypasses the Converter,
        // and the null case throws before any interaction)
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
