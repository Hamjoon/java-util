package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link CharacterConversions#toAtomicLong(Object, Converter)}.
 */
public class CharacterConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // Normal case: a Character instance should be converted to an AtomicLong
        Character ch = Character.valueOf('Z'); // Unicode value 90
        AtomicLong atomic = CharacterConversions.toAtomicLong(ch, null);
        assertNotNull("Resulting AtomicLong should not be null", atomic);
        assertEquals("AtomicLong should contain the numeric value of the character",
                (long) ch.charValue(), atomic.get());

        // Edge case: passing an incompatible type should result in a ClassCastException
        try {
            CharacterConversions.toAtomicLong("A", null);
            fail("Expected ClassCastException when converting a non‑character object");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
