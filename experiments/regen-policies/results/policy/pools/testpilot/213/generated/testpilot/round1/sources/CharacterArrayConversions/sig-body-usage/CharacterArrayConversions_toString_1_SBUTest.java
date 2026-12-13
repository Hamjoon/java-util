package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Normal conversion of a non‑empty Character array
        Character[] chars = new Character[] {'J', 'a', 'v', 'a'};
        String result = CharacterArrayConversions.toString(chars, null);
        assertEquals("Java", result);

        // Conversion of an empty Character array should yield an empty string
        Character[] empty = new Character[0];
        assertEquals("", CharacterArrayConversions.toString(empty, null));

        // Passing an object that is not a Character[] must throw ClassCastException
        try {
            Object notCharArray = new int[]{1, 2, 3};
            CharacterArrayConversions.toString(notCharArray, null);
            fail("Expected ClassCastException when passing a non‑Character[]");
        } catch (ClassCastException e) {
            // expected
        }

        // Passing null should result in NullPointerException (chars is null, then .length is accessed)
        try {
            CharacterArrayConversions.toString(null, null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
