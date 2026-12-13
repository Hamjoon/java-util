package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class ByteBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that pretends to convert any input to a CharBuffer
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("expected‑string");

        // Stub the conversion call that ByteBufferConversions.toString() will make
        Mockito.when(mockConverter.convert(any(), eq(CharBuffer.class)))
               .thenReturn(expectedBuffer);

        // Provide a real ByteBuffer (the method under test casts the first argument to ByteBuffer)
        ByteBuffer byteBuffer = ByteBuffer.allocate(0);

        // Act – invoke the method under test
        String result = ByteBufferConversions.toString(byteBuffer, mockConverter);

        // Assert – the result should be the CharBuffer's string representation
        assertThat(result, is("expected‑string"));

        // Verify that the converter was indeed asked to convert to a CharBuffer with the same ByteBuffer
        Mockito.verify(mockConverter).convert(eq(byteBuffer), eq(CharBuffer.class));
    }
}
