package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Normal case: Character array should be converted to the expected String
        Character[] chars = new Character[]{'J', 'u', 'n', 'i', 't'};
        String result = CharacterArrayConversions.toString(chars, mockConverter);
        assertEquals("JUnit", result);

        // Edge case 1: Passing an object that is not a Character[] should throw ClassCastException
        try {
            CharacterArrayConversions.toString(new int[]{1, 2, 3}, mockConverter);
            fail("Expected ClassCastException when passing a non‑Character[]");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Edge case 2: Passing null should throw NullPointerException
        try {
            CharacterArrayConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
