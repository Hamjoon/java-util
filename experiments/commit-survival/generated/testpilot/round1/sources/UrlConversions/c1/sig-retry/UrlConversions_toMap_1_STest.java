package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.net.URL;

/**
 * Tests for {@link UrlConversions#toMap(Object, Converter)}.
 */
public class UrlConversions_toMap_1_STest {

    @Test
    public void testToMap() throws Exception {
        // Arrange – a URL with all typical components
        URL url = new URL("http://example.com:8080/path/to/resource?foo=bar&baz=qux#section");

        // A mock Converter that simply returns the supplied value unchanged.
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Object.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        @SuppressWarnings("unchecked")
        CompactLinkedMap<String, Object> result =
                (CompactLinkedMap<String, Object>) UrlConversions.toMap(url, converter);

        // Assert – the map contains the expected URL parts
        assertNotNull("Resulting map must not be null", result);
        assertThat(result.keySet(),
                containsInAnyOrder("protocol", "host", "port", "path", "query", "fragment"));

        assertEquals("http", result.get("protocol"));
        assertEquals("example.com", result.get("host"));
        assertEquals(8080, result.get("port"));
        assertEquals("/path/to/resource", result.get("path"));
        assertEquals("foo=bar&baz=qux", result.get("query"));
        assertEquals("section", result.get("fragment"));

        // Verify that the converter was used (at least once) – the exact number is an implementation detail
        Mockito.verify(converter, Mockito.atLeastOnce())
               .convert(Mockito.any(), Mockito.eq(Object.class));
    }
}
