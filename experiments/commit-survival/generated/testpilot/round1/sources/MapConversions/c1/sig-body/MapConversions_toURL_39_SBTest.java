package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link MapConversions#toURL(Object, Converter)}.
 */
public class MapConversions_toURL_39_SBTest {

    @Test
    public void testToURL() throws Exception {
        // Arrange – a map that contains the URL key with a valid URL string
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        String urlString = "http://example.com/test";
        map.put("url", urlString);   // the constant URL_KEY in MapConversions is "url"

        // Mock a Converter that will be asked to convert the string to a URL
        @SuppressWarnings("unchecked")
        Converter converter = mock(Converter.class);
        URL expectedUrl = new URL(urlString);
        when(converter.convert(urlString, URL.class)).thenReturn(expectedUrl);

        // Act – invoke the method under test
        URL actual = MapConversions.toURL(map, converter);

        // Assert – the converter should have been called once and the returned URL must match
        verify(converter, times(1)).convert(urlString, URL.class);
        assertEquals("The URL returned by MapConversions.toURL should be the one supplied by the Converter",
                     expectedUrl, actual);
    }
}
