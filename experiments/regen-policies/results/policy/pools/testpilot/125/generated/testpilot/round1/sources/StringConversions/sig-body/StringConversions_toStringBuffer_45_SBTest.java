package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toStringBuffer_45_SBTest {

    @Test
    public void testToStringBuffer() {
        // Case 1: null input should return null (converter is irrelevant)
        assertNull(StringConversions.toStringBuffer(null, null));

        // Case 2: simple non‑null object (String) – should produce a StringBuffer with the same content
        String input = "hello world";
        StringBuffer sb = StringConversions.toStringBuffer(input, null);
        assertNotNull(sb);
        assertEquals("hello world", sb.toString());

        // Case 3: object with overridden toString – the buffer must contain that representation
        Object custom = new Object() {
            @Override public String toString() {
                return "customString";
            }
        };
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuffer sbCustom = StringConversions.toStringBuffer(custom, mockConverter);
        assertNotNull(sbCustom);
        assertEquals("customString", sbCustom.toString());

        // Verify that the Converter argument is never used by the method
        Converter unusedConverter = Mockito.mock(Converter.class);
        StringConversions.toStringBuffer("test", unusedConverter);
        Mockito.verifyNoInteractions(unusedConverter);
    }
}
