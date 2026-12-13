package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toByte_3_SBTest {

    @Test
    public void testToByte() {
        // Normal conversion from a Character – the byte value should be the low‑order 8 bits of the char code.
        Character chA = 'A'; // Unicode 65
        byte resultA = CharacterConversions.toByte(chA, null);
        assertEquals((byte) 65, resultA);

        // The Converter argument is ignored by the implementation, but we verify that a non‑null mock does not affect the outcome.
        Converter mockConverter = Mockito.mock(Converter.class);
        byte resultB = CharacterConversions.toByte('B', mockConverter); // Unicode 66
        assertEquals((byte) 66, resultB);

        // Passing an object that is not a Character should result in a ClassCastException.
        try {
            CharacterConversions.toByte("C", null);
            fail("Expected ClassCastException when converting a non‑Character object");
        } catch (ClassCastException expected) {
            // Expected path – test passes.
        }
    }
}
