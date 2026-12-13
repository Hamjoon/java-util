package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.net.URI;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toURI_41_SBTest {

    @Test
    public void testToURI() throws Exception {
        // Arrange: create a map that contains a non‑empty URI string under the expected key
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        String uriString = "http://example.com/path?query=123";
        map.put(MapConversions.URI_KEY, uriString);

        // Mock a Converter that will be called by MapConversions.toURI
        Converter mockConverter = mock(Converter.class);
        URI expectedUri = new URI(uriString);
        // Configure the mock to return the expected URI when asked to convert the string
        when(mockConverter.convert(uriString, URI.class)).thenReturn(expectedUri);

        // Act: invoke the method under test
        URI actual = MapConversions.toURI(map, mockConverter);

        // Assert: the returned URI is the one supplied by the mock converter
        assertEquals("The URI returned by toURI should be the one produced by the Converter",
                     expectedUri, actual);

        // Verify that the converter was invoked exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(uriString, URI.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
