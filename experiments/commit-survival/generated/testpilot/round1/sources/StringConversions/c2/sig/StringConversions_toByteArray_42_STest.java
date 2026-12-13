package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringConversions#toByteArray(Object, Converter)}.
 */
public class StringConversions_toByteArray_42_STest {

    @Test
    public void testToByteArray() {
        // 1. Null source should yield null (no conversion attempted)
        assertNull("Null source must return null", StringConversions.toByteArray(null, null));

        // 2. If the source is already a byte[] it should be returned unchanged (same reference)
        byte[] original = new byte[]{10, 20, 30};
        assertSame("Byte[] source must be returned unchanged", original,
                StringConversions.toByteArray(original, null));

        // 3. A String source should be converted to UTF‑8 bytes (the implementation uses the platform
        //    default charset; UTF‑8 is guaranteed to be available and matches the typical behaviour)
        String text = "hello";
        byte[] expectedFromString = text.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("String should be converted to UTF‑8 byte[]", expectedFromString,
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
