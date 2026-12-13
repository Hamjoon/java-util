package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;

/**
 * Tests for {@link MapConversions#toURI(Object, Converter)}.
 */
public class MapConversions_toURI_41_STest {

    @Test
    public void testToURI() throws Exception {
        // 1. Convert a String to URI – no Converter needed.
        String stringUrl = "http://example.com/test?query=1";
        URI uriFromString = MapConversions.toURI(stringUrl, null);
        assertEquals(new URI(stringUrl), uriFromString);

        // 2. Convert a java.net.URL to URI – no Converter needed.
        URL url = new URL("https://example.org/");
        URI uriFromUrl = MapConversions.toURI(url, null);
        assertEquals(url.toURI(), uriFromUrl);

        // 3. When the source object is not directly convertible, the method should delegate to the provided Converter.
        Object customObject = new Object();
        URI expectedUri = new URI("ftp://example.net/file");
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, URI.class)).thenReturn(expectedUri);

        URI uriFromCustom = MapConversions.toURI(customObject, mockConverter);
        assertSame("The Converter's result should be returned unchanged", expectedUri, uriFromCustom);
        Mockito.verify(mockConverter).convert(customObject, URI.class);
    }
}
