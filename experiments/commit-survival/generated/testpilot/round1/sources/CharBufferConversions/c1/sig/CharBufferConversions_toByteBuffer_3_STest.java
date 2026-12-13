package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toByteBuffer_3_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange: create a mock Converter and define its behaviour
        String input = "hello";
        Converter converter = mock(Converter.class);
        ByteBuffer expected = ByteBuffer.wrap(new byte[]{10, 20, 30});
        when(converter.convert(input, ByteBuffer.class)).thenReturn(expected);

        // Act: invoke the method under test
        ByteBuffer result = CharBufferConversions.toByteBuffer(input, converter);

        // Assert: the result should be exactly the ByteBuffer supplied by the mock
        assertSame("Returned ByteBuffer should be the one provided by the converter", expected, result);
        // Verify that the converter was called once with the correct arguments
        verify(converter, times(1)).convert(input, ByteBuffer.class);
    }
}
