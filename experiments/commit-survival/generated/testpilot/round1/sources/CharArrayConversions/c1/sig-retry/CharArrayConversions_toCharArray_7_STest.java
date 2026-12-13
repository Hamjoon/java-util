package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toCharArray(Object, Converter)}.
 */
public class CharArrayConversions_toCharArray_7_STest {

    @Test
    public void testToCharArray() {
        // Arrange – a mock Converter that should never be used for the cases we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should return null
        assertNull("Null source should produce null char[]",
                CharArrayConversions.toCharArray(null, mockConverter));

        // Act & Assert – converting a String should yield a char[] with the same characters
        char[] fromString = CharArrayConversions.toCharArray("hello", mockConverter);
        assertArrayEquals("String \"hello\" should be converted to matching char[]",
                new char[]{'h', 'e', 'l', 'l', 'o'}, fromString);

        // Act & Assert – converting an existing char[] should return an equivalent array
        char[] original = new char[]{'J', 'U', 'N', 'I', 'T'};
        char[] fromCharArray = CharArrayConversions.toCharArray(original, mockConverter);
        assertArrayEquals("Existing char[] should be returned unchanged (content-wise)",
                original, fromCharArray);

        // Verify – the mock Converter must not have been invoked for any of the above cases
        Mockito.verifyNoInteractions(mockConverter);
    }
}
