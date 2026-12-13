package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuffer_6_STest {

    @Test
    public void testToStringBuffer() {
        // 1. Null source should throw NullPointerException (the implementation does not accept null)
        assertThrows(NullPointerException.class,
                () -> CharBufferConversions.toStringBuffer(null, null));

        // 2. A plain String should be turned into a StringBuffer with the same characters
        StringBuffer fromString = CharBufferConversions.toStringBuffer("hello", null);
        assertNotNull(fromString);
        assertEquals("hello", fromString.toString());

        // 3. A StringBuilder should be converted to a StringBuffer with identical content
        StringBuilder sbuilder = new StringBuilder("world");
        StringBuffer fromBuilder = CharBufferConversions.toStringBuffer(sbuilder, null);
        assertNotNull(fromBuilder);
        assertEquals("world", fromBuilder.toString());

        // 4. An existing StringBuffer should be returned unchanged (same instance)
        StringBuffer original = new StringBuffer("same");
        StringBuffer fromBuffer = CharBufferConversions.toStringBuffer(original, null);
        assertSame("Existing StringBuffer should be returned as‑is", original, fromBuffer);

        // 5. For a type that CharBufferConversions does not handle directly,
        //    the supplied Converter must be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuffer expected = new StringBuffer("converted");
        // The real CharBufferConversions implementation calls converter.convert(value, StringBuffer.class)
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.eq(StringBuffer.class))).thenReturn(expected);

        StringBuffer fromOther = CharBufferConversions.toStringBuffer(42, mockConverter);
        assertSame("Result should be the object returned by the mock converter", expected, fromOther);
        Mockito.verify(mockConverter).convert(42, StringBuffer.class);
    }
}
