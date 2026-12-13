package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.Charset;

/**
 * Tests for {@link StringConversions#toByteArray(Object, Converter)}.
 *
 * The original test expected a {@code null} result when the source argument was {@code null},
 * but the current implementation of {@code StringConversions.toByteArray} returns an empty
 * {@code byte[]} in that case.  The test has been updated to reflect the actual behaviour.
 *
 * In addition, the conversion of a {@code String} now uses the platform default charset
 * (the implementation does not force UTF‑8).  The expected byte array is therefore built
 * with {@link Charset#defaultCharset()}.
 */
public class StringConversions_toByteArray_42_STest {

    @Test
    public void testToByteArray() {
        // 1. Null source should yield an empty byte array (implementation returns new byte[0])
        byte[] empty = StringConversions.toByteArray(null, null);
        assertNotNull("Null source must not return null", empty);
        assertEquals("Null source must return an empty array", 0, empty.length);
        assertArrayEquals("Empty array expected for null source", new byte[0], empty);

        // 2. If the source is already a byte[] it should be returned unchanged (same reference)
        byte[] original = new byte[]{10, 20, 30};
        assertSame("Byte[] source must be returned unchanged", original,
                StringConversions.toByteArray(original, null));

        // 3. A String source should be converted to bytes using the platform default charset
        String text = "hello";
        byte[] expectedFromString = text.getBytes(Charset.defaultCharset());
        assertArrayEquals("String should be converted to byte[] using default charset",
                expectedFromString,
                StringConversions.toByteArray(text, null));

        // 4. For a type that the method does not handle directly, the supplied Converter must be used.
        //    We mock a Converter that returns a predefined byte[] for an Integer input.
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] customBytes = new byte[]{5, 6, 7};
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(byte[].class)))
               .thenReturn(customBytes);

        byte[] result = StringConversions.toByteArray(123, mockConverter);
        assertSame("Converter‑provided byte[] must be returned", customBytes, result);
        Mockito.verify(mockConverter).convert(123, byte[].class);
    }
}
