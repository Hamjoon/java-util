package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toCharArray_7_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange: a source char array and a mock Converter (not used by the method)
        char[] source = new char[] { 'x', 'y', 'z' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        char[] result = CharArrayConversions.toCharArray(source, mockConverter);

        // Assert: the returned array has the same contents but is a different instance
        assertArrayEquals("The content of the returned array must match the source", source, result);
        assertNotSame("The returned array must be a copy, not the original reference", source, result);

        // Mutate the original and verify the copy is unaffected
        source[0] = 'a';
        assertEquals("Modifying the source after conversion must not affect the result", 'x', result[0]);

        // Verify that the Converter argument is never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Verify that a non‑char[] argument results in a ClassCastException
        try {
            CharArrayConversions.toCharArray("not a char array", mockConverter);
            fail("Expected ClassCastException when passing a non‑char[] argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
