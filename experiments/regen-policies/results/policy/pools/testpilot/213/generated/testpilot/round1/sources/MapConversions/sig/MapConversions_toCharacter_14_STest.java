package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toCharacter(Object, Converter)}.
 */
public class MapConversions_toCharacter_14_STest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter that should never be invoked for the simple cases we test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input returns null.
        assertNull("Null input should return null", MapConversions.toCharacter(null, mockConverter));

        // Act & Assert – a Character instance is returned unchanged.
        Character originalChar = 'Z';
        assertEquals("Character input should be returned unchanged",
                originalChar, MapConversions.toCharacter(originalChar, mockConverter));

        // Act & Assert – a single‑character String is converted to the corresponding Character.
        assertEquals("String \"A\" should convert to Character 'A'",
                Character.valueOf('A'), MapConversions.toCharacter("A", mockConverter));

        // Act & Assert – a Number is converted via its int value to a Character.
        Integer number = 66; // ASCII for 'B'
        assertEquals("Integer 66 should convert to Character 'B'",
                Character.valueOf('B'), MapConversions.toCharacter(number, mockConverter));

        // Verify that the mock Converter was never used during these conversions.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
