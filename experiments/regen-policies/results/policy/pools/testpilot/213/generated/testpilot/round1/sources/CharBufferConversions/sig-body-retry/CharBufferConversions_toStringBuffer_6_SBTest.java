package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link CharBufferConversions#toStringBuffer(Object, Converter)}.
 *
 * The original test passed a plain {@code Object} as the input value, which caused
 * {@code CharBufferConversions.toStringBuffer} to attempt an illegal cast to
 * {@code CharBuffer} and throw a {@code ClassCastException}.  The method expects
 * the input to be a {@code CharBuffer} (or a type that the supplied {@code Converter}
 * can turn into a {@code CharBuffer}).  To keep the test simple and deterministic we
 * provide a real {@code CharBuffer} instance as the input and verify that the
 * converter is *not* invoked.
 */
public class CharBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer_WithCharBufferInput() {
        // Arrange: a real CharBuffer containing known data and a mock Converter
        CharBuffer input = CharBuffer.wrap("mocked-content");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        StringBuffer result = CharBufferConversions.toStringBuffer(input, mockConverter);

        // Assert: the result should be a non‑null StringBuffer with the expected text
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the CharBuffer content",
                     "mocked-content", result.toString());

        // Verify: the converter's convert method should never be called because the input
        // is already a CharBuffer.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
