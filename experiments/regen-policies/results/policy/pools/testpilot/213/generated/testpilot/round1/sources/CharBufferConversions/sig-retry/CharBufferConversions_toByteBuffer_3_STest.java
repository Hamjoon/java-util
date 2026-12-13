package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toByteBuffer(Object, Converter)}.
 */
public class CharBufferConversions_toByteBuffer_3_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a CharBuffer containing known text
        CharBuffer source = CharBuffer.wrap("JUnitTest");

        // Expected ByteBuffer (UTF‑8 encoding of the same text)
        ByteBuffer expected = ByteBuffer.wrap("JUnitTest".getBytes(StandardCharsets.UTF_8));

        // Mock a ConverterOptions that returns a non‑null charset (required by the implementation)
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Mock a Converter that will be asked to convert the CharBuffer to a ByteBuffer
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ByteBuffer.class)))
               .thenReturn(expected);

        // Act – invoke the method under test
        ByteBuffer result = CharBufferConversions.toByteBuffer(source, mockConverter);

        // Assert – the result must be the ByteBuffer we prepared
        assertNotNull("Resulting ByteBuffer should not be null", result);
        assertEquals("ByteBuffer content should match expected", expected, result);

        // Verify that the converter was called exactly once with the original CharBuffer
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, ByteBuffer.class);
    }
}
