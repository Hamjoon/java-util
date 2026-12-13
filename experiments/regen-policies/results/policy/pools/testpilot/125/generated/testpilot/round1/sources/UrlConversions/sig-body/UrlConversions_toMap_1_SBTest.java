package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;

public class UrlConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange: create a URL and a mock Converter (the converter is not used by the method)
        URL url = new URL("http://example.com/path?query=1");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = UrlConversions.toMap(url, mockConverter);

        // Assert: result is a non‑null map containing exactly one entry with the correct key/value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by UrlConversions is the public constant URL_KEY
        String expectedKey = UrlConversions.URL_KEY;
        assertTrue("Map should contain the URL_KEY", result.containsKey(expectedKey));
        assertEquals("Map value should be the URL's string representation",
                url.toString(),
                result.get(expectedKey));

        // Additionally verify that the map implementation preserves insertion order (CompactMap does)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
    }
}
