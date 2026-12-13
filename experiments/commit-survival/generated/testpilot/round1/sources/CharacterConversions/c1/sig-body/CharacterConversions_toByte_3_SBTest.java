package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toByte(Object, Converter)}.
 */
public class CharacterConversions_toByte_3_SBTest {

    @Test
    public void testToByte() {
        // Normal conversion: Character 'A' (65) -> byte 65
        byte resultA = CharacterConversions.toByte('A', null);
        assertThat(resultA, Matchers.is((byte) 65));

        // Truncation test: char value 0x00FF (255) -> byte -1 (0xFF)
        char highChar = (char) 0x00FF;
        byte resultHigh = CharacterConversions.toByte(highChar, null);
        assertThat(resultHigh, Matchers.is((byte) -1));

        // Invalid type should cause a ClassCastException
        try {
            CharacterConversions.toByte("not a char", null);
            fail("Expected ClassCastException when passing a non‑character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
