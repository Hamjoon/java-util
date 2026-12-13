package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.net.URL;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UrlConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange: create a URL instance
        URL url = new URL("http://example.com/path?query=1");

        // Act: invoke the method under test (converter argument is not used)
        Map<String, Object> result = UrlConversions.toMap(url, null);

        // Assert: result is a non‑null map of the expected implementation type
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Verify the map contains exactly one entry
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));

        // Retrieve the sole key from the map (the key is defined inside UrlConversions)
        String urlKey = result.keySet().iterator().next();

        // Verify the map contains the correct key/value pair
        assertEquals("Map value should be the URL's string representation",
                url.toString(), result.get(urlKey));
    }
}
