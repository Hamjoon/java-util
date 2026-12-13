package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange: a ByteBuffer containing arbitrary data
        byte[] data = new byte[] { 1, 2, 3, 4 };
        ByteBuffer buffer = ByteBuffer.wrap(data);

        // Mock a Converter that pretends to convert any object to a CharBuffer
        Converter mockConverter = mock(Converter.class);
        CharBuffer expectedCharBuffer = CharBuffer.wrap("mocked-output");
        // The real ByteBufferConversions.toCharBuffer implementation calls
        // converter.convert(from, CharBuffer.class); we mimic that contract.
        when(mockConverter.convert(eq(buffer), eq(CharBuffer.class))).thenReturn(expectedCharBuffer);

        // Act: invoke the method under test
        String result = ByteBufferConversions.toString(buffer, mockConverter);

        // Assert: the result should be the CharBuffer's toString()
        assertThat(result, is("mocked-output"));
        // Verify that the converter was used exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(buffer), eq(CharBuffer.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
