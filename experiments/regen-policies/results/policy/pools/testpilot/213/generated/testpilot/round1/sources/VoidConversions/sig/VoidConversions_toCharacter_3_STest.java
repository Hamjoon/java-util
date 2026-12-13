package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class VoidConversions_toCharacter_3_STest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter that should never be invoked for the built‑in conversions
        Converter mockConverter = mock(Converter.class);

        // 1. Direct Character instance
        Character fromChar = 'X';
        Character resultChar = VoidConversions.toCharacter(fromChar, mockConverter);
        assertEquals(Character.valueOf('X'), resultChar);

        // 2. Single‑character String
        String fromString = "Y";
        Character resultString = VoidConversions.toCharacter(fromString, mockConverter);
        assertEquals(Character.valueOf('Y'), resultString);

        // 3. Numeric value – should be cast to char (e.g., 90 -> 'Z')
        Integer fromNumber = 90; // ASCII for 'Z'
        Character resultNumber = VoidConversions.toCharacter(fromNumber, mockConverter);
        assertEquals(Character.valueOf('Z'), resultNumber);

        // 4. Null input – should return null
        Character resultNull = VoidConversions.toCharacter(null, mockConverter);
        assertNull(resultNull);

        // 5. Invalid String (length > 1) – should throw IllegalArgumentException
        try {
            VoidConversions.toCharacter("TooLong", mockConverter);
            fail("Expected IllegalArgumentException for multi‑character String");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Verify that the mock Converter was never used
        verifyNoInteractions(mockConverter);
    }
}
