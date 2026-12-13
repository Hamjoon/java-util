package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toString(Object, Converter)}.
 */
public class CharArrayConversions_toString_2_SBUTest {

    @Test
    public void testToString() {
        // Arrange
        char[] chars = new char[] {'a', 'b', 'c'};
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – normal conversion
        String result = CharArrayConversions.toString(chars, mockConverter);

        // Assert – normal conversion yields expected string
        assertEquals("abc", result);

        // Act & Assert – null input should throw NullPointerException
        try {
            CharArrayConversions.toString(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Act & Assert – non‑char[] input should throw ClassCastException
        try {
            CharArrayConversions.toString(Integer.valueOf(42), mockConverter);
            fail("Expected ClassCastException for non‑char[] input");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
