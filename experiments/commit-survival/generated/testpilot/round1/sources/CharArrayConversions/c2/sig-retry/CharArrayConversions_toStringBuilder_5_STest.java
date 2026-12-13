package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toStringBuilder(char[], Converter)}.
 *
 * The original test attempted to pass an {@code Integer} as the source value,
 * which caused a {@code ClassCastException} because the method expects a
 * {@code char[]} (or {@code null}) as its first argument.  The fixed tests
 * verify the correct behaviour for supported inputs and also confirm that a
 * provided {@link Converter} is *not* invoked when the source is a {@code char[]}.
 */
public class CharArrayConversions_toStringBuilder_5_STest {

    /**
     * Direct conversion of a {@code char[]} should produce a {@link StringBuilder}
     * containing the same characters.
     */
    @Test
    public void testToStringBuilderWithCharArray() {
        char[] chars = new char[] {'h', 'e', 'l', 'l', 'o'};
        StringBuilder sbFromChars = CharArrayConversions.toStringBuilder(chars, null);
        assertNotNull("Resulting StringBuilder should not be null for char[] input", sbFromChars);
        assertEquals("hello", sbFromChars.toString());
    }

    /**
     * When a {@code char[]} is supplied, the {@link Converter} argument must not be used.
     * This test verifies that the converter is never invoked.
     */
    @Test
    public void testConverterIsNotUsedForCharArray() {
        // Arrange a mock converter that would throw if called
        Converter mockConverter = Mockito.mock(Converter.class);
        char[] chars = new char[] {'a', 'b', 'c'};

        // Act
        StringBuilder result = CharArrayConversions.toStringBuilder(chars, mockConverter);

        // Assert
        assertNotNull("Result should not be null", result);
        assertEquals("abc", result.toString());

        // Verify that the mock converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
