package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;

/**
 * Tests for {@link UrlConversions#toURI(Object, Converter)}.
 */
public class UrlConversions_toURI_2_STest {

    @Test
    public void testToURI() throws Exception {
        // 1. Direct URI instance – should be returned unchanged (no conversion needed)
        URI directUri = new URI("http://example.com/direct");
        assertSame("When a URI is supplied it should be returned as‑is",
                directUri,
                UrlConversions.toURI(directUri, null));

        // 2. URL instance – should be converted via URL#toURI()
        URL url = new URL("http://example.com/url");
        URI uriFromUrl = UrlConversions.toURI(url, null);
        assertEquals("URL should be converted to an equivalent URI",
                url.toURI(),
                uriFromUrl);

        // 3. String instance – should be parsed as a URI
        String uriString = "http://example.com/string";
        URI uriFromString = UrlConversions.toURI(uriString, null);
        assertEquals("String should be parsed into a URI",
                new URI(uriString),
                uriFromString);

        // 4. Fallback conversion – a type that UrlConversions does not handle directly.
        //    The supplied Converter should be invoked.
        class Dummy {}
        Dummy dummy = new Dummy();

        Converter mockConverter = Mockito.mock(Converter.class);
        URI fallbackUri = new URI("http://example.com/fallback");
        Mockito.when(mockConverter.convert(dummy, URI.class)).thenReturn(fallbackUri);

        URI result = UrlConversions.toURI(dummy, mockConverter);
        assertSame("Fallback conversion should return the value supplied by the Converter",
                fallbackUri,
                result);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(dummy, URI.class);
    }
}
