package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toCharArray(Object, Converter)}.
 */
public class ByteArrayConversions_toCharArray_4_STest {

    @Test
    public void testToCharArray() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a byte[] – the method should translate each
        //    byte to a char using an unsigned conversion (b & 0xFF).
        // -----------------------------------------------------------------
        byte[] sourceBytes = new byte[] {65, 66, -1}; // 65='A', 66='B', -1 = 0xFF
        char[] expectedFromBytes = new char[] {'A', 'B', '\u00FF'};

        // a mock Converter is required because the implementation calls
        // converter.getOptions() even for the byte[] path.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(null); // safe stub

        char[] actualFromBytes = ByteArrayConversions.toCharArray(sourceBytes, mockConverter);
        assertArrayEquals("Byte[] → char[] conversion failed", expectedFromBytes, actualFromBytes);

        // -----------------------------------------------------------------
        // 2. Conversion from a String – the method should return the same
        //    char[] as String.toCharArray().
        // -----------------------------------------------------------------
        String sourceString = "Hello, World!";
        char[] expectedFromString = sourceString.toCharArray();

        char[] actualFromString = ByteArrayConversions.toCharArray(sourceString, mockConverter);
        assertArrayEquals("String → char[] conversion failed", expectedFromString, actualFromString);

        // -----------------------------------------------------------------
        // 3. When the source object is not a byte[] or CharSequence the
        //    supplied Converter must be invoked.  We verify that the mock
        //    Converter is called exactly once and that its result is returned.
        // -----------------------------------------------------------------
        char[] converterResult = new char[] {'X', 'Y', 'Z'};
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(char[].class)))
               .thenReturn(converterResult);

        Object nonConvertible = Integer.valueOf(12345);
        char[] actualFromConverter = ByteArrayConversions.toCharArray(nonConvertible, mockConverter);

        // The mock should have been used and its result returned unchanged.
        assertSame("Result should be the exact array returned by the Converter", converterResult, actualFromConverter);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(nonConvertible, char[].class);
    }
}
