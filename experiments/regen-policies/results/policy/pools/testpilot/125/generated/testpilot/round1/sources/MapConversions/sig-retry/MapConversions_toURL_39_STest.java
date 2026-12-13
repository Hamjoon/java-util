package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toURL_39_STest {

    @Test
    public void testToURL() throws Exception {
        // 1. Null input should return null (converter not needed)
        assertNull("Null source must produce null URL", MapConversions.toURL(null, null));

        // 2. CharSequence (String) should be converted directly to URL
        String urlString = "http://example.com/path?query=123";
        URL expectedUrl = new URL(urlString);
        URL actualUrl = MapConversions.toURL(urlString, null);
        assertEquals("String should be converted to URL", expectedUrl, actualUrl);

        // 3. When the source type is not directly supported, the provided Converter must be used.
        //    We'll mock a Converter that returns a predetermined URL for an Integer input.
        Converter mockConverter = mock(Converter.class);
        Integer sourceInt = 42;
        URL convertedUrl = new URL("http://converted-from-int.com");

        // Define mock behavior: convert(source, targetClass)
        when(mockConverter.convert(sourceInt, URL.class)).thenReturn(convertedUrl);

        URL resultFromConverter = MapConversions.toURL(sourceInt, mockConverter);
        assertEquals("Converter should be invoked for unsupported types", convertedUrl, resultFromConverter);

        // Verify that the mock was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(sourceInt, URL.class);
    }
}
