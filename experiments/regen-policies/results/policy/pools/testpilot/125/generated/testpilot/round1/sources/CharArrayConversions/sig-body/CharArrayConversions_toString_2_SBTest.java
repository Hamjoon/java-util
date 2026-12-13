package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toString(Object, Converter)}.
 */
public class CharArrayConversions_toString_2_SBTest {

    @Test
    public void testToString() {
        // Arrange – a normal char[] input and a mock Converter (not used by the method)
        char[] chars = {'J', 'u', 'n', 'i', 't'};
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the char array to a String
        String result = CharArrayConversions.toString(chars, mockConverter);

        // Assert – the conversion yields the expected String and the Converter is never touched
        assertEquals("JUnit", result);
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – passing a non‑char[] should throw a ClassCastException
        Object notACharArray = "I am not a char array";
        try {
            CharArrayConversions.toString(notACharArray, mockConverter);
            fail("Expected ClassCastException when input is not a char[]");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
