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
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter converter = Mockito.mock(Converter.class);

        // Act – convert a valid Character value
        AtomicInteger result = CharacterConversions.toAtomicInteger(Character.valueOf('Z'), converter);

        // Assert – the AtomicInteger contains the numeric value of the character
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertEquals("AtomicInteger should contain the int value of 'Z' (90)", (int) 'Z', result.get());

        // Act & Assert – passing a non‑character object should result in a ClassCastException
        try {
            CharacterConversions.toAtomicInteger(Integer.valueOf(5), converter);
            fail("Expected ClassCastException when converting a non‑character object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
