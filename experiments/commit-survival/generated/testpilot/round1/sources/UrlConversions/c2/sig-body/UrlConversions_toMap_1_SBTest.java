package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.net.URL;
import java.util.Map;
import java.lang.reflect.Field;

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

        // Retrieve the key name used by UrlConversions (it is a private static final field)
        Field keyField = UrlConversions.class.getDeclaredField("URL_KEY");
        keyField.setAccessible(true);
        String urlKey = (String) keyField.get(null);

        // Verify the map contains exactly one entry with the correct key/value
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));
        assertTrue("Map should contain the URL key", result.containsKey(urlKey));
        assertEquals("Map value should be the URL's string representation",
                url.toString(), result.get(urlKey));
    }
}
