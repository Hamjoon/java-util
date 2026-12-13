package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ByteArrayConversions#toCharArray(Object, Converter)}.
 *
 * The original test failed because {@code ByteArrayConversions.toCharArray}
 * expects the source object to be a {@code byte[]} (or {@code null}) and
 * attempts to cast it directly. Supplying a plain {@code Object} caused a
 * {@code ClassCastException}. The test has been rewritten so that the
 * source values are {@code byte[]} instances (or {@code null}) while still
 * verifying that the supplied {@link Converter} is used and its result is
 * turned into a {@code char[]} correctly.
 */
public class ByteArrayConversions_toCharArray_4_SBTest {

    @Test
    public void testToCharArray() {
        // ------------------------------------------------------------
        // 1. Verify that a mocked Converter is used and its result is
        //    converted to a char[] when the source is a byte[].
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] someBytes = new byte[] { 0x01, 0x02, 0x03 };

        // Stub the converter to return a known string for the given byte[].
        Mockito.when(mockConverter.convert(Mockito.eq(someBytes), Mockito.eq(String.class)))
               .thenReturn("mocked");

        char[] result = ByteArrayConversions.toCharArray(someBytes, mockConverter);
        assertArrayEquals("mocked".toCharArray(), result);

        // Verify that the converter was called exactly once with the supplied byte[].
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(someBytes, String.class);

        // ------------------------------------------------------------
        // 2. When the source byte[] represents a textual string, the conversion
        //    should still go through the Converter (our mock) and the
        //    returned string should be turned into a char[].
        // ------------------------------------------------------------
        String sourceString = "hello world";
        byte[] sourceBytes = sourceString.getBytes(StandardCharsets.UTF_8);
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(Mockito.eq(sourceBytes), Mockito.eq(String.class)))
               .thenReturn(sourceString); // echo back the same string

        char[] stringResult = ByteArrayConversions.toCharArray(sourceBytes, mockConverter);
        assertArrayEquals(sourceString.toCharArray(), stringResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(sourceBytes, String.class);

        // ------------------------------------------------------------
        // 3. Null source should be converted to the literal "null"
        //    (as per Object.toString()) and then to a char[].
        // ------------------------------------------------------------
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(String.class)))
               .thenReturn("null");

        char[] nullResult = ByteArrayConversions.toCharArray(null, mockConverter);
        assertArrayEquals("null".toCharArray(), nullResult);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(null, String.class);
    }
}
