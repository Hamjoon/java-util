package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;

public class CharBufferConversions_toStringBuilder_7_STest {

    @Test
    public void testToStringBuilder() {
        // 1. Null input should return null (no conversion needed)
        assertNull(CharBufferConversions.toStringBuilder(null, null));

        // 2. String input should be converted to a new StringBuilder with identical content
        StringBuilder sbFromString = CharBufferConversions.toStringBuilder("hello", null);
        assertNotNull(sbFromString);
        assertEquals("hello", sbFromString.toString());

        // 3. StringBuilder input should be returned unchanged (same instance)
        StringBuilder original = new StringBuilder("world");
        StringBuilder sbFromBuilder = CharBufferConversions.toStringBuilder(original, null);
        assertSame("StringBuilder should be returned unchanged", original, sbFromBuilder);

        // 4. CharBuffer input should be converted to a StringBuilder with the same characters
        CharBuffer charBuffer = CharBuffer.wrap("buffer");
        StringBuilder sbFromCharBuffer = CharBufferConversions.toStringBuilder(charBuffer, null);
        assertNotNull(sbFromCharBuffer);
        assertEquals("buffer", sbFromCharBuffer.toString());

        // 5. Any other object should be delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuilder expected = new StringBuilder("converted");
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(StringBuilder.class))).thenReturn(expected);

        Object other = new Object();
        StringBuilder sbFromOther = CharBufferConversions.toStringBuilder(other, mockConverter);
        assertSame("Result should be the one returned by the mock Converter", expected, sbFromOther);
        Mockito.verify(mockConverter).convert(other, StringBuilder.class);
    }
}
