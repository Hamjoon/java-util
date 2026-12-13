package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class CharacterArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Normal case
        Character[] helloChars = new Character[]{'H', 'e', 'l', 'l', 'o'};
        String helloResult = CharacterArrayConversions.toString(helloChars, converter);
        assertEquals("Hello", helloResult);

        // Empty array case
        Character[] emptyChars = new Character[0];
        String emptyResult = CharacterArrayConversions.toString(emptyChars, converter);
        assertEquals("", emptyResult);

        // Invalid type case – should throw ClassCastException
        Object notCharArray = new int[]{1, 2, 3};
        try {
            CharacterArrayConversions.toString(notCharArray, converter);
            fail("Expected ClassCastException when passing non‑Character[]");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
