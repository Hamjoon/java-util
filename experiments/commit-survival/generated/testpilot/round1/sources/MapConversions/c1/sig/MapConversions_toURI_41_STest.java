package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.URI;

/**
 * Tests for {@link MapConversions#toURI(Object, Converter)}.
 */
public class MapConversions_toURI_41_STest {

    @Test
    public void testToURI() {
        // Arrange – a mock Converter that knows how to turn a String into a URI
        @SuppressWarnings("unchecked")
        Converter<URI> mockConverter = (Converter<URI>) Mockito.mock(Converter.class);
        String uriString = "http://example.com/path?query=1";
        URI expectedUri = URI.create(uriString);
        Mockito.when(mockConverter.convert(uriString, URI.class)).thenReturn(expectedUri);

        // Act – convert a String using the mock converter
        URI resultFromString = MapConversions.toURI(uriString, mockConverter);

        // Assert – the result should be the URI supplied by the mock
        assertEquals("Converted URI should match the mock's return value", expectedUri, resultFromString);
        Mockito.verify(mockConverter).convert(uriString, URI.class);

        // Act – convert a null value (should return null without invoking the converter)
        URI resultFromNull = MapConversions.toURI(null, mockConverter);
        assertNull("Converting null should yield null", resultFromNull);
        // No additional interaction with the mock for the null case
        Mockito.verifyNoMoreInteractions(mockConverter);

        // Arrange – a URI instance already; the method should return it unchanged
        URI alreadyUri = URI.create("https://already.uri/");
        // Reset mock interactions to isolate this part of the test
        Mockito.reset(mockConverter);

        // Act – pass an existing URI
        URI resultFromUri = MapConversions.toURI(alreadyUri, mockConverter);

        // Assert – the same instance should be returned and the converter must not be called
        assertSame("When the source is already a URI, the same instance should be returned", alreadyUri, resultFromUri);
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
