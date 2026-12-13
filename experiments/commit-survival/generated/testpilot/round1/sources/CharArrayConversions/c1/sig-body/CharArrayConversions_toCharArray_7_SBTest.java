package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toCharArray(Object, Converter)}.
 */
public class CharArrayConversions_toCharArray_7_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a real char[] and a mock Converter (not used by the method)
        char[] original = new char[] { 'a', 'b', 'c' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – obtain a copy via the method under test
        char[] result = CharArrayConversions.toCharArray(original, mockConverter);

        // Assert – the returned array is a different instance but with identical contents
        assertNotSame("The returned array should be a copy, not the original reference", original, result);
        assertArrayEquals("The contents of the copy should match the original", original, result);

        // Mutate the original and verify the copy is unaffected (proving a deep copy)
        original[0] = 'z';
        assertEquals("The copy must remain unchanged after the source is modified", 'a', result[0]);

        // Verify that a non‑char[] argument causes a ClassCastException
        Object notACharArray = "not a char array";
        try {
            CharArrayConversions.toCharArray(notACharArray, mockConverter);
            fail("Expected ClassCastException when passing a non‑char[] argument");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
