package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toString(Object, Converter)}.
 */
public class CharBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a CharBuffer that contains the expected string
        CharBuffer inputBuffer = CharBuffer.wrap("converted");

        // A mock Converter is supplied but should not be used because the input is already a CharBuffer
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test with a CharBuffer instance
        String result = CharBufferConversions.toString(inputBuffer, mockConverter);

        // Assert – the returned string should be the content of the CharBuffer
        assertEquals("converted", result);

        // Verify – the converter should not have been called (the method should handle CharBuffer directly)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
