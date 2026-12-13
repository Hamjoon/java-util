package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toCharacter_14_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange – a real Converter instance (the library provides a constructor with options)
        Converter converter = new Converter(new ConverterOptions());

        // 1. Convert a single‑character String
        Character fromString = MapConversions.toCharacter("Z", converter);
        assertEquals(Character.valueOf('Z'), fromString);

        // 2. Convert an existing Character (should be returned unchanged)
        Character original = Character.valueOf('x');
        Character fromChar = MapConversions.toCharacter(original, converter);
        assertEquals(original, fromChar); // value equality is sufficient

        // 3. Convert a numeric value – the numeric value is cast to char (e.g., 65 -> 'A')
        Character fromNumber = MapConversions.toCharacter(Integer.valueOf(65), converter);
        assertEquals(Character.valueOf('A'), fromNumber);

        // 4. Convert null – should return null rather than throwing an exception
        assertNull(MapConversions.toCharacter(null, converter));
    }
}
