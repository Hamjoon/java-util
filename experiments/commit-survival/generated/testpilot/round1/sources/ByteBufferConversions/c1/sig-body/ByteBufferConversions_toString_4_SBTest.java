package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteBufferConversions_toString_4_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that pretends to convert any input to a CharBuffer
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("expected‑string");
        // The real ByteBufferConversions.toString() calls ByteBufferConversions.toCharBuffer(..., converter)
        // which in turn calls converter.convert(..., CharBuffer.class).  Stub that call.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(CharBuffer.class)))
               .thenReturn(expectedBuffer);

        // Act – invoke the method under test
        String result = ByteBufferConversions.toString(new Object(), mockConverter);

        // Assert – the result should be the CharBuffer's string representation
        assertThat(result, is("expected‑string"));

        // Verify that the converter was indeed asked to convert to a CharBuffer
        Mockito.verify(mockConverter).convert(Mockito.any(), Mockito.eq(CharBuffer.class));
    }
}
