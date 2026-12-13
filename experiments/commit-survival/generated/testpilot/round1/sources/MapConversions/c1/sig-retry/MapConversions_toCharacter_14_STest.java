package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toCharacter(Object, Converter)}.
 */
public class MapConversions_toCharacter_14_STest {

    @Test
    public void testToCharacter() {
        // Use a real Converter instance – the implementation of toCharacter does not rely on any
        // special configuration, but it expects a non‑null Converter that has its internal map
        // properly initialised.
        Converter converter = new Converter();

        // 1. Null input should return null.
        assertNull("Null input must produce null", MapConversions.toCharacter(null, converter));

        // 2. Input already a Character should be returned unchanged.
        Character ch = 'Z';
        assertSame("Character input should be returned unchanged", ch,
                MapConversions.toCharacter(ch, converter));

        // 3. Single‑character String should be converted to the corresponding Character.
        assertEquals("String \"a\" should convert to Character 'a'",
                Character.valueOf('a'), MapConversions.toCharacter("a", converter));

        // 4. Numeric input (Integer) should be converted using its int value as a Unicode code point.
        //    65 is the code point for 'A'.
        assertEquals("Integer 65 should convert to Character 'A'",
                Character.valueOf('A'), MapConversions.toCharacter(Integer.valueOf(65), converter));

        // 5. Numeric input (Long) should also be handled.
        assertEquals("Long 97 should convert to Character 'a'",
                Character.valueOf('a'), MapConversions.toCharacter(Long.valueOf(97L), converter));

        // 6. A CharSequence longer than one character – the implementation is defined to take the
        //    first character. Verify that behaviour.
        assertEquals("String \"hello\" should convert to its first character 'h'",
                Character.valueOf('h'), MapConversions.toCharacter("hello", converter));
    }
}
