package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link VoidConversions#toCharacter(Object, Converter)}.
 */
public class VoidConversions_toCharacter_3_STest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter that should never be invoked by the static method
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various valid inputs
        // 1. Direct Character instance
        Character fromChar = 'B';
        Character resultChar = VoidConversions.toCharacter(fromChar, mockConverter);
        assertEquals("Character input should be returned unchanged", fromChar, resultChar);

        // 2. Single‑character String
        String fromString = "C";
        Character resultFromString = VoidConversions.toCharacter(fromString, mockConverter);
        assertEquals("Single‑character String should be converted to its char value", Character.valueOf('C'), resultFromString);

        // 3. Number (int) – should be cast to char (e.g., 68 -> 'D')
        Integer fromNumber = 68; // ASCII code for 'D'
        Character resultFromNumber = VoidConversions.toCharacter(fromNumber, mockConverter);
        assertEquals("Number should be cast to char using its int value", Character.valueOf('D'), resultFromNumber);

        // 4. Null input – should return null
        assertNull("Null input should result in null", VoidConversions.toCharacter(null, mockConverter));

        // Verify that the mock Converter was never used
        // Using verifyNoMoreInteractions which is available in all supported Mockito versions
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
