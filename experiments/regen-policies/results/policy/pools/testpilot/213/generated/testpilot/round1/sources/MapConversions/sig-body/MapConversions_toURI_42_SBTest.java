package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.net.URI;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toURI_42_SBTest {

    @Test
    public void testToURI() throws Exception {
        // Arrange – a mock Converter that will be used for non‑URI inputs
        Converter mockConverter = mock(Converter.class);
        String stringUrl = "http://example.com";
        URI expectedFromString = new URI(stringUrl);
        when(mockConverter.convert(stringUrl, URI.class)).thenReturn(expectedFromString);

        // Act – convert a String to URI via MapConversions
        URI resultFromString = MapConversions.toURI(stringUrl, mockConverter);

        // Assert – the mock was used and the result matches the expected URI
        assertEquals("The URI returned from a String input should match the mock's return value",
                     expectedFromString, resultFromString);
        verify(mockConverter, times(1)).convert(stringUrl, URI.class);

        // Reset interactions for the next part of the test
        reset(mockConverter);

        // Act – pass an already‑constructed URI; the converter should NOT be invoked
        URI alreadyUri = new URI("http://example.org");
        URI resultFromUri = MapConversions.toURI(alreadyUri, mockConverter);

        // Assert – the same instance (or an equal one) is returned and the converter is untouched
        assertEquals("When the source object is already a URI, the same value should be returned",
                     alreadyUri, resultFromUri);
        verifyNoInteractions(mockConverter);
    }
}
