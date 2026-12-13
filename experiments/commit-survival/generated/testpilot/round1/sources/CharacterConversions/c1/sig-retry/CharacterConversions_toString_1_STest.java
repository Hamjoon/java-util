package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toString(Object, Converter)}.
 */
public class CharacterConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Mock a Converter – it will only be used for the custom object case.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should return the literal string "null" (as per current implementation).
        assertEquals("null", CharacterConversions.toString(null, converter));

        // 2. A plain String should be returned unchanged.
        assertEquals("hello", CharacterConversions.toString("hello", converter));

        // 3. A Character should be converted to a one‑character String.
        assertEquals("a", CharacterConversions.toString('a', converter));

        // 4. A char[] should be turned into a String containing the same characters.
        assertEquals("ab", CharacterConversions.toString(new char[]{'a', 'b'}, converter));

        // 5. For an arbitrary object, the supplied Converter should be invoked.
        Object custom = new Object();
        Mockito.when(converter.convert(custom, String.class)).thenReturn("converted");

        String result = CharacterConversions.toString(custom, converter);
        assertEquals("converted", result);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(converter).convert(custom, String.class);
    }
}
