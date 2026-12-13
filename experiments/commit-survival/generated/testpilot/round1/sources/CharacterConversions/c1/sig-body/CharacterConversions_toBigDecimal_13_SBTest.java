package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for {@link CharacterConversions#toBigDecimal(Object, Converter)}.
 */
public class CharacterConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Normal character conversion: 'A' -> 65
        Character chA = 'A';
        BigDecimal bdA = CharacterConversions.toBigDecimal(chA, null);
        assertEquals(BigDecimal.valueOf(65), bdA);

        // Numeric character conversion: '0' -> 48
        Character chZero = '0';
        BigDecimal bdZero = CharacterConversions.toBigDecimal(chZero, null);
        assertEquals(BigDecimal.valueOf(48), bdZero);

        // Highest BMP character: '\uFFFF' -> 65535
        Character chMax = '\uFFFF';
        BigDecimal bdMax = CharacterConversions.toBigDecimal(chMax, null);
        assertEquals(BigDecimal.valueOf(65535), bdMax);

        // Passing a non‑character should result in a ClassCastException
        try {
            CharacterConversions.toBigDecimal("not a char", null);
            fail("Expected ClassCastException when converting a non‑character object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
