package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toStringBuilder(Object, Converter)}.
 *
 * The original test passed a {@link String} as the source object, which caused
 * {@code CharBufferConversions.toStringBuilder} to attempt a direct cast to
 * {@link CharBuffer} and throw a {@link ClassCastException}. The method under
 * test expects the source to be a {@code CharBuffer} (or a type that the
 * supplied {@link Converter} can convert to a {@code CharBuffer}).  This fixed
 * version supplies a proper {@code CharBuffer} instance and verifies that the
 * conversion logic works without invoking the mock {@link Converter}.
 */
public class CharBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a CharBuffer source and a mock Converter (not used in this path)
        String original = "Hello, CharBuffer!";
        CharBuffer source = CharBuffer.wrap(original);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        StringBuilder result = CharBufferConversions.toStringBuilder(source, mockConverter);

        // Assert – the StringBuilder should contain exactly the characters from the source CharBuffer
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("StringBuilder content does not match expected value",
                     original, result.toString());

        // Verify that the mock Converter was not called (the method works directly with CharBuffer)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
