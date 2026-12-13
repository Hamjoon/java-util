package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharArrayConversions_toCharArray_7_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a source char array
        char[] source = new char[] { 'x', 'y', 'z' };

        // Act – convert using the static method (converter argument is not used in the implementation)
        char[] result = CharArrayConversions.toCharArray(source, null);

        // Assert – a new array is returned (not the same reference)
        assertNotSame("Result should be a copy, not the original array reference", source, result);
        // Assert – the contents are equal
        assertArrayEquals("Result array should contain the same characters as the source", source, result);

        // Mutate the original and verify the copy is unaffected
        source[0] = 'a';
        assertEquals("Copy must remain unchanged after source modification", 'x', result[0]);

        // Verify that a null source triggers a NullPointerException (as the implementation dereferences the array)
        try {
            CharArrayConversions.toCharArray(null, null);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // Expected path – test passes
        }
    }
}
