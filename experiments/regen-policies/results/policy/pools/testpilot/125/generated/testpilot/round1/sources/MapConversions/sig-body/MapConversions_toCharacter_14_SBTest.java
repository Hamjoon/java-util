package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toCharacter_14_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange – a real Converter instance (the library provides a default constructor)
        Converter converter = new Converter();

        // 1. Convert a single‑character String
        Character fromString = MapConversions.toCharacter("Z", converter);
        assertEquals(Character.valueOf('Z'), fromString);

        // 2. Convert an existing Character (should be returned unchanged)
        Character original = Character.valueOf('x');
        Character fromChar = MapConversions.toCharacter(original, converter);
        assertSame(original, fromChar); // same instance for Character caching is acceptable

        // 3. Convert a numeric value – the numeric value is cast to char (e.g., 65 -> 'A')
        Character fromNumber = MapConversions.toCharacter(Integer.valueOf(65), converter);
        assertEquals(Character.valueOf('A'), fromNumber);

        // 4. Convert null – should return null rather than throwing an exception
        assertNull(MapConversions.toCharacter(null, converter));
    }
}
