package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toShort_4_SBTest {

    @Test
    public void testToShort() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal conversion from a Character
        Character chA = 'A';
        short expectedA = (short) (char) chA;
        assertEquals("Conversion of 'A' should match expected short value", expectedA,
                CharacterConversions.toShort(chA, mockConverter));

        // 2. Edge case: highest char value (0xFFFF) which overflows short
        Character chMax = '\uFFFF';
        short expectedMax = (short) (char) chMax; // results in -1
        assertEquals("Conversion of '\\uFFFF' should overflow to -1", expectedMax,
                CharacterConversions.toShort(chMax, mockConverter));

        // 3. Verify that a non‑Character argument causes a ClassCastException
        try {
            CharacterConversions.toShort(Integer.valueOf(123), mockConverter);
            fail("Expected ClassCastException when passing a non‑Character object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
