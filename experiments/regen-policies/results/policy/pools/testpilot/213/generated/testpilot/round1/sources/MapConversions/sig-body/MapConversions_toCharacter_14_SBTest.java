package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toCharacter(Object, Converter)}.
 */
public class MapConversions_toCharacter_14_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter that should not be used for the simple cases we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct Character input – should be returned unchanged
        Character fromChar = 'Z';
        Character resultChar = MapConversions.toCharacter(fromChar, mockConverter);
        assertEquals("Character input should be returned unchanged", fromChar, resultChar);

        // 2. Single‑character String – should be converted to the corresponding Character
        String fromString = "M";
        Character resultString = MapConversions.toCharacter(fromString, mockConverter);
        assertEquals("Single‑character String should be converted to Character", Character.valueOf('M'), resultString);

        // 3. Null input – should return null (no conversion attempted)
        assertNull("Null input should result in null", MapConversions.toCharacter(null, mockConverter));

        // Verify that the mock Converter was never invoked for these simple conversions
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
