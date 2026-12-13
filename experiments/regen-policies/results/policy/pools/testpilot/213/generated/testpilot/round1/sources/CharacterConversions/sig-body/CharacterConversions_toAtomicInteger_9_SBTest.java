package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;

public class CharacterConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Normal conversion: a Character should be converted to an AtomicInteger
        Character ch = 'A';
        AtomicInteger atomic = CharacterConversions.toAtomicInteger(ch, null);
        assertEquals("AtomicInteger value should match the char code", (int) ch.charValue(), atomic.get());

        // Invalid conversion: passing a non‑char object should result in a ClassCastException
        try {
            CharacterConversions.toAtomicInteger(Integer.valueOf(5), null);
            fail("Expected ClassCastException when converting a non‑char object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
