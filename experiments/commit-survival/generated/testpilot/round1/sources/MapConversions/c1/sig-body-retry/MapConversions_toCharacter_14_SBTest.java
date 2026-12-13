package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class MapConversions_toCharacter_14_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange – a real Converter instance (the default implementation is sufficient for simple types)
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct Character input should be returned unchanged
        Character ch = 'X';
        assertEquals("Direct Character should be returned unchanged",
                ch,
                MapConversions.toCharacter(ch, converter));

        // 2. Single‑character String should be converted to the corresponding Character
        String singleChar = "Y";
        assertEquals("Single‑character String should be converted to Character",
                Character.valueOf('Y'),
                MapConversions.toCharacter(singleChar, converter));

        // 3. Integer representing a Unicode code point should be converted to the corresponding Character
        Integer codePoint = (int) 'Z';
        assertEquals("Integer code point should be converted to Character",
                Character.valueOf('Z'),
                MapConversions.toCharacter(codePoint, converter));

        // 4. Null input should result in null output (no conversion performed)
        assertNull("Null input should return null",
                MapConversions.toCharacter(null, converter));

        // 5. Empty String should return null (cannot be converted to a Character)
        assertNull("Empty String should return null",
                MapConversions.toCharacter("", converter));

        // 6. String longer than one character should return the first character
        // (MapConversions follows the same rule as StringUtilities.toChar)
        String longer = "AB";
        assertEquals("String longer than one character should return its first character",
                Character.valueOf('A'),
                MapConversions.toCharacter(longer, converter));
    }
}
