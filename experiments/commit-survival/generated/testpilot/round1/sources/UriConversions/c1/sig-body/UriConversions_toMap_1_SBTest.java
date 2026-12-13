package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URI;
import java.util.Map;
import org.mockito.Mockito;

public class UriConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange: create a sample URI and a mock Converter (not used by the method)
        URI uri = new URI("http://example.com/path?query=1");
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = UriConversions.toMap(uri, converter);

        // Assert: result is a non‑null map containing exactly one entry with the proper key/value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by UriConversions is defined as URI_KEY; verify the entry matches the URI string
        assertTrue("Map should contain the URI_KEY", result.containsKey(UriConversions.URI_KEY));
        assertEquals("Map value should be the string representation of the URI",
                uri.toString(),
                result.get(UriConversions.URI_KEY));
    }
}
