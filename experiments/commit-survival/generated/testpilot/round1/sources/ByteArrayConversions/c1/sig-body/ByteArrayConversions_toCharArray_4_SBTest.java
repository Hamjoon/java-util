package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toCharArray(Object, Converter)}.
 */
public class ByteArrayConversions_toCharArray_4_SBTest {

    @Test
    public void testToCharArray() {
        // ------------------------------------------------------------
        // 1. Verify that a mocked Converter is used and its result is
        //    converted to a char[].
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Object someObject = new Object();

        // Stub the converter to return a known string for any input.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("mocked");

        char[] result = ByteArrayConversions.toCharArray(someObject, mockConverter);
        assertArrayEquals("mocked".toCharArray(), result);

        // Verify that the converter was called exactly once with the supplied object.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(someObject, String.class);

        // ------------------------------------------------------------
        // 2. When the source object is already a String, the conversion
        //    should still go through the Converter (our mock) and the
        //    returned string should be turned into a char[].
        // ------------------------------------------------------------
        String sourceString = "hello world";
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(sourceString, String.class))
               .thenReturn(sourceString); // echo back the same string

        char[] stringResult = ByteArrayConversions.toCharArray(sourceString, mockConverter);
        assertArrayEquals(sourceString.toCharArray(), stringResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(sourceString, String.class);

        // ------------------------------------------------------------
        // 3. Null source should be converted to the literal "null"
        //    (as per Object.toString()) and then to a char[].
        // ------------------------------------------------------------
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(null, String.class))
               .thenReturn("null");

        char[] nullResult = ByteArrayConversions.toCharArray(null, mockConverter);
        assertArrayEquals("null".toCharArray(), nullResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(null, String.class);
    }
}
