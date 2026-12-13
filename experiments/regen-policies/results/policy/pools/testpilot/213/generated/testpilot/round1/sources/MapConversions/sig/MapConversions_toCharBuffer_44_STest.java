package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class MapConversions_toCharBuffer_44_STest {

    @Test
    public void testToCharBuffer() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that will be used only for the
        // "unknown" type case.
        // ------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        Object unknown = new Object();
        CharBuffer convertedBuffer = CharBuffer.wrap("converted");
        when(mockConverter.convert(eq(unknown), eq(CharBuffer.class))).thenReturn(convertedBuffer);

        // ------------------------------------------------------------
        // Act & Assert – null input returns null
        // ------------------------------------------------------------
        assertNull("null source should produce null", MapConversions.toCharBuffer(null, mockConverter));

        // ------------------------------------------------------------
        // Act & Assert – CharBuffer input should be returned unchanged
        // ------------------------------------------------------------
        CharBuffer original = CharBuffer.wrap("hello");
        CharBuffer resultFromCharBuffer = MapConversions.toCharBuffer(original, mockConverter);
        assertSame("CharBuffer input should be returned as‑is", original, resultFromCharBuffer);
        assertThat(resultFromCharBuffer.toString(), is("hello"));

        // ------------------------------------------------------------
        // Act & Assert – String input should be converted to a CharBuffer
        // ------------------------------------------------------------
        CharBuffer resultFromString = MapConversions.toCharBuffer("world", mockConverter);
        assertNotNull("String should be converted to a CharBuffer", resultFromString);
        assertThat(resultFromString.toString(), is("world"));

        // ------------------------------------------------------------
        // Act & Assert – char[] input should be converted to a CharBuffer
        // ------------------------------------------------------------
        CharBuffer resultFromArray = MapConversions.toCharBuffer(new char[]{'a', 'b', 'c'}, mockConverter);
        assertNotNull("char[] should be converted to a CharBuffer", resultFromArray);
        assertThat(resultFromArray.toString(), is("abc"));

        // ------------------------------------------------------------
        // Act & Assert – unknown type should delegate to the Converter
        // ------------------------------------------------------------
        CharBuffer resultFromUnknown = MapConversions.toCharBuffer(unknown, mockConverter);
        assertSame("Converter result should be returned for unknown types", convertedBuffer, resultFromUnknown);
        verify(mockConverter, times(1)).convert(eq(unknown), eq(CharBuffer.class));
    }
}
