package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toString_4_SBTest {

    @Test
    public void testToString_WithCharBufferInput() {
        // Arrange – a mock Converter (should not be used for a CharBuffer input)
        Converter mockConverter = mock(Converter.class);

        // The CharBuffer that will be passed directly to the method under test
        CharBuffer inputBuffer = CharBuffer.wrap("mocked result");

        // Act – invoke the method under test
        String actual = CharBufferConversions.toString(inputBuffer, mockConverter);

        // Assert – the returned String must be the content of the CharBuffer
        assertEquals("mocked result", actual);

        // Verify – the Converter should not have been called because the value is already a CharBuffer
        verifyNoInteractions(mockConverter);
    }
}
