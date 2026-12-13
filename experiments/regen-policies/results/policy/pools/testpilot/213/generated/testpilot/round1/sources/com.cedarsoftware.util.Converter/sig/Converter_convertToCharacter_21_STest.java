package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_21_STest {

    @Test
    public void testConvertToCharacter() {
        // Direct Character instance
        Character fromChar = 'A';
        Character resultChar = Converter.convertToCharacter(fromChar);
        assertEquals(Character.valueOf('A'), resultChar);

        // String of length 1
        String fromString = "Z";
        Character resultFromString = Converter.convertToCharacter(fromString);
        assertEquals(Character.valueOf('Z'), resultFromString);

        // Integer representing a Unicode code point
        Integer fromInt = 65; // 'A'
        Character resultFromInt = Converter.convertToCharacter(fromInt);
        assertEquals(Character.valueOf('A'), resultFromInt);

        // Long representing a Unicode code point
        Long fromLong = 66L; // 'B'
        Character resultFromLong = Converter.convertToCharacter(fromLong);
        assertEquals(Character.valueOf('B'), resultFromLong);

        // Null input should return null
        assertNull(Converter.convertToCharacter(null));
    }
}
