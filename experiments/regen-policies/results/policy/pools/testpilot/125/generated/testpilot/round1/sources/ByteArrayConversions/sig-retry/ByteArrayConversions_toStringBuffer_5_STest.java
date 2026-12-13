package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class ByteArrayConversions_toStringBuffer_5_STest {

    @Test
    public void testToStringBuffer() {
        // ----- 1. Convert a byte[] to a StringBuffer via a mocked Converter -----
        byte[] data = new byte[] { 72, 101, 108, 108, 111 }; // "Hello"
        Converter converter = Mockito.mock(Converter.class);
        // The Converter is expected to be asked to convert the byte[] to a String.
        Mockito.when(converter.convert(Mockito.eq(data), Mockito.eq(String.class)))
               .thenReturn("Hello");

        StringBuffer sbFromBytes = ByteArrayConversions.toStringBuffer(data, converter);
        assertNotNull("Resulting StringBuffer should not be null", sbFromBytes);
        assertEquals("Hello", sbFromBytes.toString());

        // ----- 2. Pass an existing StringBuffer – should return a buffer with the same content -----
        StringBuffer original = new StringBuffer("World");
        StringBuffer sbFromBuffer = ByteArrayConversions.toStringBuffer(original, converter);
        assertNotNull("Resulting StringBuffer should not be null", sbFromBuffer);
        assertEquals("World", sbFromBuffer.toString());

        // ----- 3. Null input should yield null result -----
        assertNull("Null input must produce null output",
                ByteArrayConversions.toStringBuffer(null, converter));
    }
}
