package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Map;

/**
 * Tests the UrlConversions.toMap(Object, Converter) method.
 */
public class UrlConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange: create a URL instance and a mock Converter (not used by the method)
        URL url = new URL("https://example.com/path?query=123");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static method under test
        Map<String, Object> result = UrlConversions.toMap(url, mockConverter);

        // Assert: the result map should contain exactly one entry with the proper key and value
        assertNotNull("Result map must not be null", result);
        assertEquals("Result map must contain exactly one entry", 1, result.size());

        // The key used by UrlConversions is defined as a constant string "url"
        // (the original test tried to obtain it via reflection, but the field does not exist)
        String expectedKey = "url";

        // Verify that the map contains the expected key and that the value matches url.toString()
        assertTrue("Result map must contain the URL key", result.containsKey(expectedKey));
        assertEquals("Map value must be the URL string", url.toString(), result.get(expectedKey));

        // Additionally, demonstrate Hamcrest usage for readability
        assertThat("Map should have entry for URL key with correct value",
                result, Matchers.hasEntry(expectedKey, (Object) url.toString()));
    }
}
