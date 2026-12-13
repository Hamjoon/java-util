package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toString(Object, Converter)}.
 */
public class ByteBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that returns a known CharBuffer
        Converter converter = Mockito.mock(Converter.class);
        ByteBuffer source = ByteBuffer.allocate(0);                     // a ByteBuffer instance required by the method
        CharBuffer buffer = CharBuffer.wrap("expectedValue"); // the CharBuffer the mock will return

        // When the converter is asked to convert the source ByteBuffer to a CharBuffer,
        // it should return the prepared buffer.
        Mockito.when(converter.convert(source, CharBuffer.class)).thenReturn(buffer);

        // Act – invoke the method under test
        String result = ByteBufferConversions.toString(source, converter);

        // Assert – the result should be the string representation of the CharBuffer
        assertEquals("expectedValue", result);

        // Verify – the converter was called exactly once with the correct arguments
        Mockito.verify(converter, Mockito.times(1)).convert(source, CharBuffer.class);
    }
}
