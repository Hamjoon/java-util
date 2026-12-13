package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;

import static org.junit.Assert.*;

public class MapConversions_toURI_42_STest {

    @Test
    public void testToURI() throws Exception {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        URI expected = new URI("http://example.com/path");
        URL url = new URL("http://example.com/path");

        // Mock the converter to handle URL → URI conversion
        Mockito.when(converter.convert(url, URI.class)).thenReturn(expected);

        // Act & Assert

        // 1. Null input should return null (converter should not be invoked)
        assertNull(MapConversions.toURI(null, converter));
        Mockito.verifyNoInteractions(converter);

        // 2. Input already a URI should be returned unchanged
        URI resultFromUri = MapConversions.toURI(expected, converter);
        assertSame("URI instance should be returned unchanged", expected, resultFromUri);
        // No conversion should have been performed
        Mockito.verifyNoMoreInteractions(converter);

        // 3. Input as a CharSequence (String) should be parsed via URI.create()
        String uriString = "http://example.com/path";
        URI resultFromString = MapConversions.toURI(uriString, converter);
        assertEquals("String should be converted to equivalent URI", expected, resultFromString);
        // Still no interaction with the mock converter
        Mockito.verifyNoMoreInteractions(converter);

        // 4. Input as a URL should be delegated to the Converter
        URI resultFromUrl = MapConversions.toURI(url, converter);
        assertSame("Converter should supply the URI for a URL input", expected, resultFromUrl);
        // Verify that the converter was called exactly once with the URL and target type URI
        Mockito.verify(converter, Mockito.times(1)).convert(url, URI.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
