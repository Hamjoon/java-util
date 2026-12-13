package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CharArrayConversions_toCharArray_7_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange: a source char array
        char[] original = new char[] { 'x', 'y', 'z' };

        // Act: convert using the method under test
        char[] result = CharArrayConversions.toCharArray(original, null);

        // Assert: the returned array is a copy, not the same instance
        assertNotSame("Result should be a new array instance", original, result);
        // Assert: the contents are identical
        assertArrayEquals("Result should contain the same characters", original, result);

        // Mutate the original and verify the copy is unaffected
        original[0] = 'a';
        assertEquals("Copy must remain unchanged after source mutation", 'x', result[0]);

        // Verify that a non‑char[] input causes a ClassCastException
        try {
            CharArrayConversions.toCharArray("not a char array", null);
            fail("Expected ClassCastException when input is not a char[]");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
