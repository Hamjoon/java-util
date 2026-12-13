package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Map;

public class UriConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange: create a sample URI and a mock Converter (not used by the method)
        URI uri = new URI("http://example.com/path?query=1");
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map result = UriConversions.toMap(uri, converter);

        // Assert: result is non‑null and of the expected type
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be a Map", result instanceof Map);

        // The map should contain exactly one entry: the URI_KEY mapped to the URI string
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertThat("Map should contain the correct URI entry",
                result,
                Matchers.hasEntry(UriConversions.URI_KEY, uri.toString()));

        // Additionally verify that the concrete implementation is a CompactMap with insertion order
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
        // Insertion order test: add a second entry and ensure order is preserved
        ((Map<String, Object>) result).put("secondKey", "secondValue");
        assertEquals("first entry should still be the URI_KEY",
                UriConversions.URI_KEY,
                ((Map<String, Object>) result).keySet().iterator().next());
    }
}
