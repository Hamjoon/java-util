package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toURI(Object, Converter)}.
 */
public class MapConversions_toURI_41_SBTest {

    @Test
    public void testToURI() throws Exception {
        // Arrange – a map that contains a non‑empty "URI" entry (the key expected by MapConversions).
        CompactLinkedMap map = new CompactLinkedMap();
        String uriString = "http://example.com";
        map.put("URI", uriString);   // <-- key must be "URI", "value", or "_v"

        // Mock a Converter that will be asked to convert the string to a URI.
        Converter mockConverter = Mockito.mock(Converter.class);
        URI expectedUri = new URI(uriString);
        Mockito.when(mockConverter.convert(uriString, URI.class)).thenReturn(expectedUri);

        // Act – invoke the method under test.
        URI actualUri = MapConversions.toURI(map, mockConverter);

        // Assert – the returned URI is the one supplied by the mock and the mock was called exactly once.
        assertEquals(
                "The URI returned by MapConversions.toURI should be the one produced by the Converter",
                expectedUri,
                actualUri);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(uriString, URI.class);
    }
}
