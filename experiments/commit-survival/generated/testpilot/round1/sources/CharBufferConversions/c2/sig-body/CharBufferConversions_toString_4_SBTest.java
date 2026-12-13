package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that always returns a known CharBuffer
        Converter mockConverter = mock(Converter.class);
        CharBuffer mockedBuffer = CharBuffer.wrap("mocked result");
        when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(mockedBuffer);

        // Act – invoke the method under test
        String actual = CharBufferConversions.toString("any input value", mockConverter);

        // Assert – the returned String must be the content of the mocked CharBuffer
        assertEquals("mocked result", actual);

        // Verify – the Converter was called exactly once with the original object and CharBuffer.class
        verify(mockConverter, times(1)).convert("any input value", CharBuffer.class);
    }
}
