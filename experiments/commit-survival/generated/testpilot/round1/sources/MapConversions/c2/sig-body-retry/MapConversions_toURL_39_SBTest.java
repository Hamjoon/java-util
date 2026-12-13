package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.net.URL;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toURL(Object, Converter)}.
 */
public class MapConversions_toURL_39_SBTest {

    @Test
    public void testToURL() throws Exception {
        // Arrange: a map containing a non‑empty URL string under a key that MapConversions recognises.
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        String urlString = "http://example.com";

        // MapConversions looks for the keys "URL", "value", or "_v".  Use "URL" here.
        map.put("URL", urlString);

        // Mock a Converter that will be asked to convert the string to a URL.
        Converter converter = Mockito.mock(Converter.class);
        URL expectedUrl = new URL(urlString);
        Mockito.when(converter.convert(urlString, URL.class)).thenReturn(expectedUrl);

        // Act: invoke the method under test.
        URL actualUrl = MapConversions.toURL(map, converter);

        // Assert: the returned URL is the one supplied by the mock and the mock was called exactly once.
        assertEquals(expectedUrl, actualUrl);
        Mockito.verify(converter, Mockito.times(1)).convert(urlString, URL.class);
    }
}
