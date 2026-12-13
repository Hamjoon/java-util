package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;

import static org.junit.Assert.*;

public class UrlConversions_toURI_2_STest {

    @Test
    public void testToURI() throws Exception {
        // -----------------------------------------------------------------
        // 1. Convert a well‑formed String to a URI
        // -----------------------------------------------------------------
        String urlString = "http://example.com/path?query=1";
        Converter mockConverter = Mockito.mock(Converter.class); // not used for String conversion
        URI fromString = UrlConversions.toURI(urlString, mockConverter);
        assertEquals(new URI(urlString), fromString);

        // -----------------------------------------------------------------
        // 2. Convert a java.net.URL to a URI
        // -----------------------------------------------------------------
        URL url = new URL(urlString);
        URI fromUrl = UrlConversions.toURI(url, mockConverter);
        assertEquals(url.toURI(), fromUrl);

        // -----------------------------------------------------------------
        // 3. Pass an existing URI – the same instance should be returned
        // -----------------------------------------------------------------
        URI original = new URI(urlString);
        URI fromUri = UrlConversions.toURI(original, mockConverter);
        assertSame("When the source is already a URI the same instance must be returned", original, fromUri);

        // -----------------------------------------------------------------
        // 4. When the source type is unknown, UrlConversions should delegate to the supplied Converter
        // -----------------------------------------------------------------
        class Dummy {}

        Dummy dummy = new Dummy();
        URI expectedFromDummy = new URI("http://converted.com");

        // Stub the mock Converter so that it returns the expected URI for the Dummy instance
        Mockito.when(mockConverter.convert(Mockito.eq(dummy), Mockito.eq(URI.class)))
               .thenReturn(expectedFromDummy);

        URI fromDummy = UrlConversions.toURI(dummy, mockConverter);
        assertSame("The Converter's result must be returned for unknown source types", expectedFromDummy, fromDummy);
    }
}
