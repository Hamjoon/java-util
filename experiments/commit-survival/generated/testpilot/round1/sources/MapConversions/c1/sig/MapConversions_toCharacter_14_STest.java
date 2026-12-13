package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toCharacter(Object, Converter)}.
 */
public class MapConversions_toCharacter_14_STest {

    @Test
    public void testToCharacter() {
        // Create a mock Converter – the implementation of toCharacter does not rely on it for the
        // simple cases we are testing, but the method signature requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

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
