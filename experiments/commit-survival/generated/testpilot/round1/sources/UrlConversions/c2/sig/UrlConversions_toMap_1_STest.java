package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Map;

public class UrlConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a URL with several query parameters (including an encoded space)
        String url = "http://example.com/path?foo=1&bar=true&baz=hello%20world";

        // Mock a Converter that simply returns the original String value for any conversion request
        @SuppressWarnings("unchecked")
        Converter<Object> converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.anyString(), Mockito.any(Class.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // Assert – the result should be a CompactLinkedMap (the library’s default map implementation)
        assertThat(result, instanceOf(CompactLinkedMap.class));

        // Basic URL components
        assertEquals("http", result.get("protocol"));
        assertEquals("example.com", result.get("host"));
        assertEquals("/path", result.get("path"));
        // The port is not specified in the URL, so it should be -1 (the default for java.net.URL)
        assertEquals(-1, result.get("port"));

        // Query parameters should be parsed into a nested map
        @SuppressWarnings("unchecked")
        Map<String, Object> queryMap = (Map<String, Object>) result.get("query");
        assertNotNull("Query map must not be null", queryMap);
        assertThat(queryMap.keySet(), containsInAnyOrder("foo", "bar", "baz"));
        assertEquals("1", queryMap.get("foo"));
        assertEquals("true", queryMap.get("bar"));
        assertEquals("hello world", queryMap.get("baz")); // decoded space

        // Verify that the converter was invoked exactly once for each query value
        Mockito.verify(converter, Mockito.times(3))
               .convert(Mockito.anyString(), Mockito.any(Class.class));
    }
}
