package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toCharArray(Object, Converter)}.
 */
public class CharBufferConversions_toCharArray_5_STest {

    @Test
    public void testToCharArray() {
        // -----------------------------------------------------------------
        // 1. Verify that a CharSequence (String) is converted without using the
        //    supplied Converter.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        char[] fromString = CharBufferConversions.toCharArray("hello", mockConverter);
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);
        // No interaction with the mock – the method should handle Strings itself.
        Mockito.verifyZeroInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. Verify that a non‑convertible object is delegated to the Converter.
        // -----------------------------------------------------------------
        Object customObj = new Object();
        char[] expectedFromConverter = new char[]{'x', 'y', 'z'};
        // Stub the mock to return a known char[] when asked to convert the custom object.
        Mockito.when(mockConverter.convert(customObj, char[].class)).thenReturn(expectedFromConverter);

        char[] fromCustom = CharBufferConversions.toCharArray(customObj, mockConverter);
        // The result should be exactly the array supplied by the mock.
        assertSame("Result should be the array returned by the Converter", expectedFromConverter, fromCustom);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, char[].class);

        // -----------------------------------------------------------------
        // 3. Verify that a null source returns null (and does not touch the Converter).
        // -----------------------------------------------------------------
        char[] fromNull = CharBufferConversions.toCharArray(null, mockConverter);
        assertNull("Converting null should yield null", fromNull);
        // No additional interactions beyond the one already verified.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
