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
        // Create a mock Converter that can be used for fallback conversion.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Default fallback: just call toString() on the source object.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object src = invocation.getArgument(0);
                   return src == null ? null : src.toString();
               });

        // 1. Null input should return null (no conversion attempted).
        assertNull("Null source must produce null result",
                CharBufferConversions.toStringBuffer(null, mockConverter));

        // 2. CharSequence (String) – should be turned into a StringBuffer directly.
        StringBuffer sbFromString = CharBufferConversions.toStringBuffer("hello", mockConverter);
        assertNotNull("Result must not be null for a non‑null String", sbFromString);
        assertEquals("hello", sbFromString.toString());

        // 3. char[] – should be converted without invoking the Converter.
        char[] chars = new char[]{'a', 'b', 'c'};
        StringBuffer sbFromCharArray = CharBufferConversions.toStringBuffer(chars, mockConverter);
        assertEquals("abc", sbFromCharArray.toString());

        // Verify that the mock Converter was never called for the char[] case.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // 4. StringBuilder – should be converted directly.
        StringBuilder builder = new StringBuilder("builder");
        StringBuffer sbFromBuilder = CharBufferConversions.toStringBuffer(builder, mockConverter);
        assertEquals("builder", sbFromBuilder.toString());

        // 5. An arbitrary object – conversion should be delegated to the Converter.
        Object custom = new Object() {
            @Override public String toString() { return "customObject"; }
        };
        // Stub the converter to return a specific string for this object.
        Mockito.when(mockConverter.convert(custom, String.class)).thenReturn("converted");

        StringBuffer sbFromCustom = CharBufferConversions.toStringBuffer(custom, mockConverter);
        assertEquals("converted", sbFromCustom.toString());

        // Verify that the converter was indeed called for the custom object.
        Mockito.verify(mockConverter).convert(custom, String.class);
    }
}
