package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class CharacterConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // A character (digit or not) is converted to its Unicode code point.
        // The current implementation of CharacterConversions.toAtomicLong does not
        // interpret digit characters as their numeric value, it simply uses the
        // char's code point. Therefore we assert against the code point.
        AtomicLong atomicDigit = CharacterConversions.toAtomicLong('7', null);
        assertNotNull("Result should not be null for digit character", atomicDigit);
        assertEquals("Digit character '7' should become its code point (55L)",
                (long) '7', atomicDigit.get());

        // Non‑digit character should also be converted to its Unicode code point.
        AtomicLong atomicLetter = CharacterConversions.toAtomicLong('Z', null);
        assertNotNull("Result should not be null for non‑digit character", atomicLetter);
        assertEquals("Character 'Z' should become its code point",
                (long) 'Z', atomicLetter.get());

        // A Number should be converted directly to an AtomicLong.
        AtomicLong atomicNumber = CharacterConversions.toAtomicLong(123L, null);
        assertNotNull("Result should not be null for a Number", atomicNumber);
        assertEquals("Number 123L should become 123L", 123L, atomicNumber.get());
    }
}
