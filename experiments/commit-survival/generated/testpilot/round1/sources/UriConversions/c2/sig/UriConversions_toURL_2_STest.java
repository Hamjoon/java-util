package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;

import static org.junit.Assert.*;

public class UriConversions_toURL_2_STest {

    @Test
    public void testToURL() throws Exception {
        // 1. Convert a String to URL
        String urlString = "http://example.com";
        URL urlFromString = UriConversions.toURL(urlString, null);
        assertEquals(new URL(urlString), urlFromString);

        // 2. Convert a URI to URL
        URI uri = new URI(urlString);
        URL urlFromUri = UriConversions.toURL(uri, null);
        assertEquals(new URL(urlString), urlFromUri);

        // 3. Pass an already‑converted URL – should be returned unchanged (same instance)
        URL originalUrl = new URL(urlString);
        URL urlFromUrl = UriConversions.toURL(originalUrl, null);
        assertSame(originalUrl, urlFromUrl);

        // 4. Use a Converter for an unknown type
        class Dummy {}
        Dummy dummy = new Dummy();
        URL expectedConvertedUrl = new URL("http://converted.com");

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dummy, URL.class)).thenReturn(expectedConvertedUrl);

        URL urlFromDummy = UriConversions.toURL(dummy, mockConverter);
        assertSame(expectedConvertedUrl, urlFromDummy);
        Mockito.verify(mockConverter).convert(dummy, URL.class);
    }
}
