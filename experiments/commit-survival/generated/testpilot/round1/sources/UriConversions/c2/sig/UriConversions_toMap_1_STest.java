package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.net.URI;
import java.util.Map;

import static org.junit.Assert.*;

public class UriConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a complex URI string and a mock Converter (not used by the method itself)
        String uriString = "http://user:pass@host.com:8080/path/to/resource?param1=value1&param2=value2#section";
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert from a String
        Map<String, Object> mapFromString = UriConversions.toMap(uriString, mockConverter);

        // Act – convert from a java.net.URI instance
        URI uriObject = URI.create(uriString);
        Map<String, Object> mapFromUri = UriConversions.toMap(uriObject, mockConverter);

        // Assert – both results are non‑null and of the expected concrete type
        assertNotNull(mapFromString);
        assertNotNull(mapFromUri);
        assertTrue(mapFromString instanceof CompactLinkedMap);
        assertTrue(mapFromUri instanceof CompactLinkedMap);

        // Assert – the map contains the expected components
        for (Map<String, Object> map : new Map[]{mapFromString, mapFromUri}) {
            assertEquals("http", map.get("scheme"));
            assertEquals("user:pass", map.get("userInfo"));
            assertEquals("host.com", map.get("host"));
            assertEquals(8080, map.get("port"));
            assertEquals("/path/to/resource", map.get("path"));
            assertEquals("param1=value1&param2=value2", map.get("query"));
            assertEquals("section", map.get("fragment"));
        }

        // Additional sanity – the two maps are equal (conversion is deterministic)
        assertEquals(mapFromString, mapFromUri);
    }
}
