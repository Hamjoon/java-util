package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.CharBuffer;
import java.util.HashMap;
import java.util.Map;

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
        // Helper map used for all calls – the key "value" will be
        // overwritten for each scenario.
        // ------------------------------------------------------------
        Map<String, Object> map = new HashMap<>();

        // ------------------------------------------------------------
        // Act & Assert – null input returns null
        // ------------------------------------------------------------
        map.put("value", null);
        assertNull("null source should produce null",
                MapConversions.toCharBuffer(map, "value", mockConverter));

        // ------------------------------------------------------------
        // Act & Assert – CharBuffer input should be returned unchanged
        // ------------------------------------------------------------
        CharBuffer original = CharBuffer.wrap("hello");
        map.put("value", original);
        CharBuffer resultFromCharBuffer = MapConversions.toCharBuffer(map, "value", mockConverter);
        assertSame("CharBuffer input should be returned as‑is", original, resultFromCharBuffer);
        assertThat(resultFromCharBuffer.toString(), is("hello"));

        // ------------------------------------------------------------
        // Act & Assert – String input should be converted to a CharBuffer
        // ------------------------------------------------------------
        map.put("value", "world");
        CharBuffer resultFromString = MapConversions.toCharBuffer(map, "value", mockConverter);
        assertNotNull("String should be converted to a CharBuffer", resultFromString);
        assertThat(resultFromString.toString(), is("world"));

        // ------------------------------------------------------------
        // Act & Assert – char[] input should be converted to a CharBuffer
        // ------------------------------------------------------------
        map.put("value", new char[]{'a', 'b', 'c'});
        CharBuffer resultFromArray = MapConversions.toCharBuffer(map, "value", mockConverter);
        assertNotNull("char[] should be converted to a CharBuffer", resultFromArray);
        assertThat(resultFromArray.toString(), is("abc"));

        // ------------------------------------------------------------
        // Act & Assert – unknown type should delegate to the Converter
        // ------------------------------------------------------------
        map.put("value", unknown);
        CharBuffer resultFromUnknown = MapConversions.toCharBuffer(map, "value", mockConverter);
        assertSame("Converter result should be returned for unknown types",
                convertedBuffer, resultFromUnknown);
        verify(mockConverter, times(1)).convert(eq(unknown), eq(CharBuffer.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
