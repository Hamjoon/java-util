package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;

/**
 * Tests for {@link CharBufferConversions#toStringBuilder(Object, Converter)}.
 */
public class CharBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // 1. null input should return null (no conversion possible)
        assertNull(CharBufferConversions.toStringBuilder(null, null));

        // 2. String input should be converted to a new StringBuilder with the same content
        String str = "hello";
        StringBuilder sbFromString = CharBufferConversions.toStringBuilder(str, null);
        assertNotNull(sbFromString);
        assertEquals(str, sbFromString.toString());

        // 3. StringBuilder input should be returned unchanged (same instance)
        StringBuilder original = new StringBuilder("world");
        StringBuilder sbFromBuilder = CharBufferConversions.toStringBuilder(original, null);
        assertSame("StringBuilder should be returned unchanged", original, sbFromBuilder);

        // 4. CharBuffer input should be converted to a StringBuilder with identical characters
        CharBuffer charBuffer = CharBuffer.wrap("buffer");
        StringBuilder sbFromCharBuffer = CharBufferConversions.toStringBuilder(charBuffer, null);
        assertNotNull(sbFromCharBuffer);
        assertEquals("buffer", sbFromCharBuffer.toString());

        // 5. An arbitrary object should be delegated to the supplied Converter
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuilder expected = new StringBuilder("converted");
        Mockito.when(mockConverter.convert(custom, StringBuilder.class)).thenReturn(expected);

        StringBuilder sbFromCustom = CharBufferConversions.toStringBuilder(custom, mockConverter);
        assertSame("Result should be whatever the mock converter returns", expected, sbFromCustom);
        Mockito.verify(mockConverter).convert(custom, StringBuilder.class);
    }
}
