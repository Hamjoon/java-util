package com.cedarsoftware.util.convert;

import org.junit.Test;

import static org.junit.Assert.*;

public class BooleanConversions_toCharacter_12_STest {

    @Test
    public void testToCharacter() {
        // a real Converter instance is required – the library provides a default implementation
        Converter converter = new Converter();

        // Boolean true should be converted to the character '1'
        assertEquals('1', BooleanConversions.toCharacter(Boolean.TRUE, converter));

        // Boolean false should be converted to the character '0'
        assertEquals('0', BooleanConversions.toCharacter(Boolean.FALSE, converter));

        // A Character instance should be returned unchanged
        assertEquals('a', BooleanConversions.toCharacter('a', converter));
        assertEquals('Z', BooleanConversions.toCharacter(Character.valueOf('Z'), converter));

        // A single‑character String should be converted to the corresponding char
        assertEquals('b', BooleanConversions.toCharacter("b", converter));
        assertEquals('X', BooleanConversions.toCharacter(new String("X"), converter));

        // Null input should result in a NullPointerException (as per library contract)
        try {
            BooleanConversions.toCharacter(null, converter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Empty String should cause an IllegalArgumentException
        try {
            BooleanConversions.toCharacter("", converter);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Multi‑character String should also cause an IllegalArgumentException
        try {
            BooleanConversions.toCharacter("ab", converter);
            fail("Expected IllegalArgumentException for multi‑character string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
