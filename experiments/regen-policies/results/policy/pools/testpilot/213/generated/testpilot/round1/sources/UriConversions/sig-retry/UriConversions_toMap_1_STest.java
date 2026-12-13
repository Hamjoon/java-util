package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Map;

/**
 * Tests for {@link UriConversions#toMap(Object, Converter)}.
 */
public class UriConversions_toMap_1_STest {

    @Test
    public void testToMap() throws Exception {
        // Arrange – a URI with a query string
        URI uri = new URI("http://example.com/path?name=John&age=30");

        // Mock a Converter that simply returns the supplied value unchanged
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.anyString(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – convert the **query string** of the URI to a Map
        // UriConversions.toMap expects a query string (e.g., "name=John&age=30"),
        // not the whole URI object.
        Map<?, ?> result = UriConversions.toMap(uri.getQuery(), mockConverter);

        // Assert – the map contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertThat(result, Matchers.hasEntry("name", "John"));
        assertThat(result, Matchers.hasEntry("age", "30"));
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify that the converter was invoked for each query value
        Mockito.verify(mockConverter, Mockito.times(2))
               .convert(Mockito.anyString(), Mockito.eq(String.class));
    }
}
