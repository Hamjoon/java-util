package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link UrlConversions#toMap(Object, Converter)}.
 */
public class UrlConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a fairly complete URL string
        String url = "https://example.com:8443/path/to/resource?param1=value1&param2=value2#section";

        // A mock Converter – UrlConversions does not depend on any conversion in this scenario,
        // but the method signature requires it.
        Converter converter = Mockito.mock(Converter.class);
        // The mock is not expected to be called; if it is, the test will still pass because
        // the default behaviour of a Mockito mock is to return null/zero values.

        // Act – convert the URL string to a map
        Map<String, Object> result = UrlConversions.toMap(url, converter);

        // Assert – the map must contain the expected URL components
        assertNotNull("Resulting map should not be null", result);
        assertThat(result, Matchers.allOf(
                Matchers.hasEntry("protocol", "https"),
                Matchers.hasEntry("host", "example.com"),
                Matchers.hasEntry("port", 8443),
                Matchers.hasEntry("path", "/path/to/resource"),
                Matchers.hasEntry("query", "param1=value1&param2=value2"),
                Matchers.hasEntry("fragment", "section")
        ));

        // Additionally verify that the map is a CompactMap (the implementation used by UrlConversions)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
    }
}
