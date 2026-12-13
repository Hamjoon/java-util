package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Map;

import static org.junit.Assert.*;

public class UriConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a complex URI string and a mock Converter (not used by the method itself)
        String uriString = "http://user:pass@host.com:8080/path/to/resource?param1=value1&param2=value2#section";
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert from a java.net.URI instance (the method expects a URI, not a raw String)
        URI uriObject = URI.create(uriString);
        Map<String, Object> mapFromUri = UriConversions.toMap(uriObject, mockConverter);

        // Assert – result is non‑null and of the expected concrete type
        assertNotNull(mapFromUri);
        assertTrue(mapFromUri instanceof CompactLinkedMap);

        // Assert – the map contains the expected components
        assertEquals("http", mapFromUri.get("scheme"));
        assertEquals("user:pass", mapFromUri.get("userInfo"));
        assertEquals("host.com", mapFromUri.get("host"));
        assertEquals(8080, mapFromUri.get("port"));
        assertEquals("/path/to/resource", mapFromUri.get("path"));
        assertEquals("param1=value1&param2=value2", mapFromUri.get("query"));
        assertEquals("section", mapFromUri.get("fragment"));

        // Additional sanity – converting the same URI again yields an equal map (deterministic)
        Map<String, Object> mapFromUriAgain = UriConversions.toMap(URI.create(uriString), mockConverter);
        assertEquals(mapFromUri, mapFromUriAgain);
    }
}
