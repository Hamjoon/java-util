package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;

import static org.junit.Assert.*;

public class ByteBufferConversions_toStringBuilder_7_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a simple ByteBuffer as the source object
        ByteBuffer source = ByteBuffer.wrap(new byte[]{10, 20, 30});

        // Mock a Converter that will be asked to convert the ByteBuffer to a CharBuffer
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        CharBuffer mockedCharBuffer = CharBuffer.wrap("converted‑value");
        Mockito.when(converter.convert(Mockito.eq(source), Mockito.eq(CharBuffer.class)))
               .thenReturn(mockedCharBuffer);

        // Act – invoke the method under test
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, converter);

        // Assert – the returned StringBuilder contains the expected characters
        assertNotNull("Resulting StringBuilder must not be null", result);
        assertEquals("converted‑value", result.toString());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.eq(source), Mockito.eq(CharBuffer.class));
    }
}
