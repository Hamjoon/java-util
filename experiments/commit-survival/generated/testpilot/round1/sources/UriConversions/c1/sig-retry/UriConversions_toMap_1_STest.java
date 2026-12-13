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
    public void testToMap() throws Exception {
        // Arrange – a mock Converter that simply returns the supplied value unchanged
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // A simple URI‑style query string wrapped in a java.net.URI instance
        URI uri = new URI("http://example.com?foo=bar&baz=qux");

        // Act – invoke the method under test
        Map<?, ?> result = UriConversions.toMap(uri, mockConverter);

        // Assert – basic contract checks
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Value for key 'foo' is incorrect", "bar", result.get("foo"));
        assertEquals("Value for key 'baz' is incorrect", "qux", result.get("baz"));

        // Verify that the converter was invoked once per value
        Mockito.verify(mockConverter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.any());
    }
}
