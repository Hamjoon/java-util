package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link CharArrayConversions#toStringBuilder(Object, Converter)}.
 *
 * The original test passed a {@code String} as the source value, which caused
 * {@code CharArrayConversions} to attempt a direct cast to {@code char[]}
 * and resulted in a {@code ClassCastException}.  The method expects a
 * {@code char[]} (or an object that can be safely cast to one), so the test
 * now supplies a {@code char[]} directly.  The {@link Converter} is still
 * mocked to verify that it is *not* used for this code path.
 */
public class CharArrayConversions_toStringBuilder_5_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange
        // The source value must be a char[]; using a String would cause a cast error.
        String original = "JUnitTest";
        char[] sourceChars = original.toCharArray();

        // A mock Converter is supplied because the method signature requires it,
        // but the implementation should not invoke it when the source is already a char[].
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        StringBuilder result = CharArrayConversions.toStringBuilder(sourceChars, mockConverter);

        // Assert
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content should match the original string",
                     original, result.toString());

        // Verify that the converter was never called – the method should use the
        // char[] directly without delegating to the Converter.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
