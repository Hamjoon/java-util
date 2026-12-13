package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Map;

import static org.junit.Assert.*;

public class UriConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a sample URI and a mock Converter (not used by the method)
        URI sampleUri = URI.create("https://example.com/path?query=123");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = UriConversions.toMap(sampleUri, mockConverter);

        // Assert: result should be a CompactLinkedMap containing the correct entry
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the key and value
        assertTrue("Map should contain the URI_KEY",
                result.containsKey(UriConversions.URI_KEY));
        assertEquals("Value for URI_KEY should be the string representation of the URI",
                sampleUri.toString(),
                result.get(UriConversions.URI_KEY));
    }
}
