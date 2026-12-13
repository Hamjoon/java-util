package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toStringBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a mock Converter that always returns a known CharBuffer
        Converter mockConverter = Mockito.mock(Converter.class);
        CharBuffer expectedCharBuffer = CharBuffer.wrap("mocked‑output");
        // The real ByteBufferConversions implementation calls Converter.convert(Object, Class)
        // (or a similar method) to obtain a CharBuffer.  We stub any such call to return our buffer.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(CharBuffer.class)))
               .thenReturn(expectedCharBuffer);

        // Act – invoke the method under test with a ByteBuffer (not a raw byte[])
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 0x01, 0x02, 0x03 });
        StringBuffer result = ByteBufferConversions.toStringBuffer(source, mockConverter);

        // Assert – the result should be a non‑null StringBuffer containing the mocked text
        assertNotNull("Resulting StringBuffer must not be null", result);
        assertThat("Result should be a StringBuffer", result, instanceOf(StringBuffer.class));
        assertEquals("StringBuffer content must match the mocked CharBuffer",
                     expectedCharBuffer.toString(),
                     result.toString());

        // Verify that the mock was actually used
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.eq(source), Mockito.eq(CharBuffer.class));
    }
}
