package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharBuffer(Object, Converter)}.
 */
public class StringConversions_toCharBuffer_41_SBTest {

    @Test
    public void testToCharBuffer() {
        // 1. Simple String input – should be wrapped unchanged.
        CharBuffer cbString = StringConversions.toCharBuffer("hello", null);
        assertEquals("hello", cbString.toString());

        // 2. Non‑String input – the object's toString() should be used.
        CharBuffer cbInteger = StringConversions.toCharBuffer(123, Mockito.mock(Converter.class));
        assertEquals("123", cbInteger.toString());

        // 3. Null input – the implementation treats null as the literal "null".
        CharBuffer cbNull = StringConversions.toCharBuffer(null, null);
        assertEquals("null", cbNull.toString());

        // 4. Verify that the supplied Converter is never consulted.
        Converter mockConverter = Mockito.mock(Converter.class);
        StringConversions.toCharBuffer("unused", mockConverter);
        // Updated to the current Mockito API
        Mockito.verifyNoInteractions(mockConverter);
    }
}
