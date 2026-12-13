package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link StringConversions#toClass(Object, Converter)}.
 */
public class StringConversions_toClass_20_SBTest {

    @Test
    public void testToClass() {
        // No need for a real Converter – the implementation falls back to the
        // thread‑context ClassLoader when the supplied Converter is null.
        Converter converter = null;

        // Valid class name (with surrounding whitespace) should be resolved.
        Class<?> result = StringConversions.toClass(" java.lang.String ", converter);
        assertEquals(String.class, result);

        // Invalid class name should result in an IllegalArgumentException whose
        // message contains the original (trimmed) string.
        try {
            StringConversions.toClass("com.this.does.not.Exist", converter);
            fail("Expected IllegalArgumentException for unknown class name");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert String 'com.this.does.not.Exist' to class"));
        }
    }
}
