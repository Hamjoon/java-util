package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharBuffer(Object, Converter)}.
 */
public class StringConversions_toCharBuffer_41_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange – a mock Converter that should never be used by the method
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should be converted to the string "null"
        CharBuffer cbNull = StringConversions.toCharBuffer(null, mockConverter);
        assertNotNull("CharBuffer should not be null for null input", cbNull);
        assertEquals("null", cbNull.toString());
        assertEquals(4, cbNull.length());

        // Act & Assert – a regular String input
        CharBuffer cbString = StringConversions.toCharBuffer("hello", mockConverter);
        assertNotNull(cbString);
        assertEquals("hello", cbString.toString());
        assertEquals(5, cbString.length());

        // Act & Assert – an arbitrary Object (Integer) input
        CharBuffer cbInt = StringConversions.toCharBuffer(12345, mockConverter);
        assertNotNull(cbInt);
        assertEquals("12345", cbInt.toString());
        assertEquals(5, cbInt.length());

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
