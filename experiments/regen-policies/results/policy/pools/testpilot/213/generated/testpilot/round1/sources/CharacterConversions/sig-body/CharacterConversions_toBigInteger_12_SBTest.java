package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link CharacterConversions#toBigInteger(Object, Converter)}.
 */
public class CharacterConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // -------------------------------------------------
        // 1. Valid conversion: a Character (or autoboxed char)
        // -------------------------------------------------
        Character ch = 'Z';
        BigInteger expected = BigInteger.valueOf('Z'); // 90
        BigInteger actual = CharacterConversions.toBigInteger(ch, null);
        assertEquals("Conversion of Character 'Z' should yield its numeric value as BigInteger",
                     expected, actual);

        // -------------------------------------------------
        // 2. Invalid conversion: an object that cannot be cast to char
        // -------------------------------------------------
        try {
            CharacterConversions.toBigInteger(Integer.valueOf(65), null);
            fail("Expected ClassCastException when converting a non‑character object");
        } catch (ClassCastException e) {
            // Expected path – the method attempts a direct cast to char,
            // which fails for non‑character types.
            assertThat(e.getMessage(), org.hamcrest.Matchers.anything());
        }
    }
}
