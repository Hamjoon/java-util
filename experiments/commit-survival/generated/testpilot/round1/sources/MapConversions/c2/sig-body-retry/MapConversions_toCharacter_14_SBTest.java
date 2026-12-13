package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toCharacter_14_SBTest {

    @Test
    public void testToCharacter() {
        // Create a real Converter instance – the constructor now requires a ConverterOptions object.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Convert from a single‑character String.
        Character result = MapConversions.toCharacter("Z", converter);
        assertEquals(Character.valueOf('Z'), result);

        // 2. Convert from a Character instance (auto‑boxing/unboxing).
        result = MapConversions.toCharacter('Y', converter);
        assertEquals(Character.valueOf('Y'), result);

        // 3. Convert from a Number – the numeric value is interpreted as a Unicode code point.
        result = MapConversions.toCharacter(65, converter); // 65 == 'A'
        assertEquals(Character.valueOf('A'), result);

        // 4. Null input should yield null rather than throwing.
        result = MapConversions.toCharacter(null, converter);
        assertNull(result);

        // 5. An empty String cannot be converted to a character and must raise an exception.
        try {
            MapConversions.toCharacter("", converter);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
