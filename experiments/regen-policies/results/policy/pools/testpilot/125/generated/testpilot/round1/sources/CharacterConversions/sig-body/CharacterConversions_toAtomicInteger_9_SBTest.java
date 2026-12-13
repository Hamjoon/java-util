package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toAtomicInteger(Object, Converter)}.
 */
public class CharacterConversions_toAtomicInteger_9_SBTest {

    @Test
    public void testToAtomicInteger() {
        // ----- happy path ----------------------------------------------------
        Character ch = 'Z';                     // Unicode 90
        AtomicInteger ai = CharacterConversions.toAtomicInteger(ch, Mockito.mock(Converter.class));
        assertNotNull("Resulting AtomicInteger should not be null", ai);
        assertEquals("AtomicInteger should contain the numeric value of the char",
                     (int) ch.charValue(), ai.get());

        // ----- error path ----------------------------------------------------
        try {
            // Passing a non‑char object should cause a ClassCastException
            CharacterConversions.toAtomicInteger("not a char", Mockito.mock(Converter.class));
            fail("Expected ClassCastException when converting a non‑char object");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
