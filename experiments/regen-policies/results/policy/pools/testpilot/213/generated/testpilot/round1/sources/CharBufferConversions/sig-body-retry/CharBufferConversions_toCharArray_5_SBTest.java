package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toCharArray(Object, Converter)}.
 */
public class CharBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a mock Converter (not actually used because we pass CharBuffer directly)
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);

        // Normal (non‑empty) CharBuffer conversion
        String sourceString = "HelloWorld";
        CharBuffer sourceBuffer = CharBuffer.wrap(sourceString.toCharArray());

        // Empty CharBuffer conversion – should result in an empty char array
        CharBuffer emptyBuffer = CharBuffer.wrap(new char[0]);

        // Act – invoke the method under test for both inputs
        char[] resultNonEmpty = CharBufferConversions.toCharArray(sourceBuffer, mockConverter);
        char[] resultEmpty    = CharBufferConversions.toCharArray(emptyBuffer, mockConverter);

        // Assert – verify the non‑empty conversion yields the exact characters
        assertNotNull("Result for non‑empty input must not be null", resultNonEmpty);
        assertThat("Result length must match source length", resultNonEmpty.length, is(sourceString.length()));
        assertThat("Result characters must equal source characters",
                new String(resultNonEmpty), is(sourceString));

        // Assert – verify the empty conversion yields an empty array (no remaining chars)
        assertNotNull("Result for empty input must not be null", resultEmpty);
        assertThat("Result for empty input must be empty", resultEmpty.length, is(0));
        // The implementation returns a shared EMPTY_CHAR_ARRAY; we only need to ensure it is empty
        assertArrayEquals("Empty array must be equal to a freshly created empty array",
                new char[0], resultEmpty);
    }
}
