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
        // Arrange – a mock Converter that returns a known CharBuffer for any input
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedBuffer = CharBuffer.wrap("mocked‑value");
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(CharBuffer.class)))
               .thenReturn(expectedBuffer);

        // Act – call toString with a non‑CharBuffer source object
        String resultFromObject = CharBufferConversions.toString(new Object(), mockConverter);

        // Assert – the returned string should be the content of the mocked CharBuffer
        assertEquals("mocked‑value", resultFromObject);
        // Verify that the converter was invoked exactly once for the above call
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(CharBuffer.class));

        // Act – call toString with a CharBuffer already; the method should simply return its toString()
        CharBuffer directBuffer = CharBuffer.wrap("direct‑value");
        String resultFromCharBuffer = CharBufferConversions.toString(directBuffer, mockConverter);

        // Assert – the returned string should be the CharBuffer's content, no conversion needed
        assertEquals("direct‑value", resultFromCharBuffer);
        // The mock should not have been asked to convert the CharBuffer again
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
