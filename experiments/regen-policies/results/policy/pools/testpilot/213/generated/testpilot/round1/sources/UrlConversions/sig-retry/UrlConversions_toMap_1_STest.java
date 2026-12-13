package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.collection.IsMapWithSize.aMapWithSize;

import org.mockito.Mockito;

import java.net.URL;
import java.util.Map;

/**
 * Tests for {@link UrlConversions#toMap(Object, Converter)}.
 */
public class UrlConversions_toMap_1_STest {

    @Test
    public void testToMap() throws Exception {
        // Arrange – a URL with all components populated
        URL url = new URL("https://user:pass@example.com:8080/path/to/resource?query=123#section");

        // Mock a Converter that simply returns the supplied value (identity conversion)
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // Assert – the map contains the expected URL parts
        assertNotNull("Result map must not be null", result);
        assertThat(result, aMapWithSize(greaterThanOrEqualTo(7)));

        assertEquals("Protocol must be extracted", "https", result.get("protocol"));
        assertEquals("Host must be extracted", "example.com", result.get("host"));
        assertEquals("Port must be extracted", 8080, result.get("port"));
        assertEquals("Path must be extracted", "/path/to/resource", result.get("path"));
        assertEquals("Query must be extracted", "query=123", result.get("query"));
        assertEquals("Reference (fragment) must be extracted", "section", result.get("ref"));
        assertEquals("User info must be extracted", "user:pass", result.get("userInfo"));

        // Some implementations also expose a 'file' entry (path + query)
        assertEquals("File must be path plus query", "/path/to/resource?query=123", result.get("file"));
    }
}
