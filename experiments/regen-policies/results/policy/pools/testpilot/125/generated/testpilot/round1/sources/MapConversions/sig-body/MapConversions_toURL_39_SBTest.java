package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class MapConversions_toURL_39_SBTest {

    @Test
    public void testToURL() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Obtain the key used by MapConversions for the URL entry.
        Field keyField = MapConversions.class.getDeclaredField("URL_KEY");
        keyField.setAccessible(true);
        String urlKey = (String) keyField.get(null);

        // Build the source map containing a non‑empty URL string.
        String urlString = "http://example.com";
        Map<String, Object> source = new HashMap<>();
        source.put(urlKey, urlString);

        // Mock the Converter that MapConversions expects.
        Converter mockConverter = Mockito.mock(Converter.class);
        URL expectedUrl = new URL(urlString);
        when(mockConverter.convert(urlString, URL.class)).thenReturn(expectedUrl);

        // ----- act -----------------------------------------------------------
        URL actual = MapConversions.toURL(source, mockConverter);

        // ----- assert --------------------------------------------------------
        assertEquals("The URL returned by toURL should be the one supplied by the Converter",
                expectedUrl, actual);
        // Verify that the converter was invoked exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(urlString, URL.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
