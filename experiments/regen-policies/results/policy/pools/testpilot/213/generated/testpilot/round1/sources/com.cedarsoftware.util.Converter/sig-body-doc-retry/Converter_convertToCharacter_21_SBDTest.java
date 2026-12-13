package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_21_SBDTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull(Converter.convertToCharacter(null));

        // Input already a Character should be returned unchanged (value equality)
        Character original = 'Z';
        assertEquals(original, Converter.convertToCharacter(original));

        // String of length 1 should be converted to the corresponding Character
        assertEquals(Character.valueOf('A'), Converter.convertToCharacter("A"));

        // Numeric types should be converted using their int value as a Unicode code point
        assertEquals(Character.valueOf('0'), Converter.convertToCharacter(48));          // int -> '0'
        assertEquals(Character.valueOf('A'), Converter.convertToCharacter(65L));        // long -> 'A'
        assertEquals(Character.valueOf('B'), Converter.convertToCharacter(66.0f));      // float -> 'B'
        assertEquals(Character.valueOf('C'), Converter.convertToCharacter(67.0d));      // double -> 'C'

        // An object that cannot be converted should cause a conversion exception
        Exception ex = assertThrows(Exception.class, () -> Converter.convertToCharacter(new Object()));
        // The exact message may vary across implementations, so we only verify that an exception was thrown.
        assertNotNull(ex);
    }
}
