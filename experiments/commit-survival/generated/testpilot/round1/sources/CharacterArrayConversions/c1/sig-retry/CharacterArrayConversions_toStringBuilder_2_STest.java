package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuilder(Object, Converter)}.
 */
public class CharacterArrayConversions_toStringBuilder_2_STest {

    @Test
    public void testToStringBuilder_withPrimitiveCharArray() {
        // 1. char[] input – should produce a StringBuilder with the same text.
        char[] primitiveChars = new char[] {'a', 'b', 'c'};
        StringBuilder sbFromPrimitive = CharacterArrayConversions.toStringBuilder(primitiveChars, null);
        assertNotNull("Result must not be null for a char[] input", sbFromPrimitive);
        assertEquals("abc", sbFromPrimitive.toString());
    }

    @Test
    public void testToStringBuilder_withNullInput() {
        // 2. null input – the method should return null rather than throwing.
        assertNull("Null input must yield null output",
                CharacterArrayConversions.toStringBuilder(null, null));
    }
}
