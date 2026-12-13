package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_22_SDTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull(Converter.convertToCharacter(null));

        // Character input should be returned unchanged
        Character original = 'Z';
        assertEquals(original, Converter.convertToCharacter(original));

        // Single‑character String should be converted to the corresponding Character
        assertEquals(Character.valueOf('A'), Converter.convertToCharacter("A"));

        // Numeric input should be converted using the numeric value as a Unicode code point
        // 66 is the code point for 'B'
        assertEquals(Character.valueOf('B'), Converter.convertToCharacter(Integer.valueOf(66)));

        // Boolean true/false are converted to 'T'/'F' respectively (as defined by the Converter)
        assertEquals(Character.valueOf('T'), Converter.convertToCharacter(Boolean.TRUE));
        assertEquals(Character.valueOf('F'), Converter.convertToCharacter(Boolean.FALSE));
    }
}
