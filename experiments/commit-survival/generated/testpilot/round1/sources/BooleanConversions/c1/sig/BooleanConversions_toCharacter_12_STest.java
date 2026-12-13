package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class BooleanConversions_toCharacter_12_STest {

    @Test
    public void testToCharacter() {
        // Boolean true should be converted to the character '1'
        assertEquals('1', BooleanConversions.toCharacter(Boolean.TRUE, null));

        // Boolean false should be converted to the character '0'
        assertEquals('0', BooleanConversions.toCharacter(Boolean.FALSE, null));

        // A Character instance should be returned unchanged
        assertEquals('a', BooleanConversions.toCharacter('a', null));
        assertEquals('Z', BooleanConversions.toCharacter(Character.valueOf('Z'), null));

        // A single‑character String should be converted to the corresponding char
        assertEquals('b', BooleanConversions.toCharacter("b", null));
        assertEquals('X', BooleanConversions.toCharacter(new String("X"), null));

        // Null input should result in a NullPointerException (as per library contract)
        try {
            BooleanConversions.toCharacter(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Empty String should cause an IllegalArgumentException
        try {
            BooleanConversions.toCharacter("", null);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Multi‑character String should also cause an IllegalArgumentException
        try {
            BooleanConversions.toCharacter("ab", null);
            fail("Expected IllegalArgumentException for multi‑character string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
