package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URI;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import org.mockito.Mockito;

/**
 * Tests for {@link UriConversions#toURL(Object, Converter)}.
 *
 * The {@code UriConversions.toURL} implementation only supports {@link URI} and {@link URL}
 * inputs (and returns {@code null} for any other type, including {@code String}).
 * This test verifies those supported paths and the null‑handling contract.
 */
public class UriConversions_toURL_2_STest {

    @Test
    public void testToURL() throws MalformedURLException, URISyntaxException {
        // Arrange – a mock Converter (the implementation does not use it for the supported types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a java.net.URI to URL
        URI uri = new URI("https://example.org/path?query=1");
        URL urlFromUri = UriConversions.toURL(uri, mockConverter);
        assertNotNull("URL conversion from URI should not be null", urlFromUri);
        assertEquals("URL obtained from URI must be equal to URI.toURL()", uri.toURL(), urlFromUri);

        // 2. Pass an existing URL – the method should return the same instance (or an equal one)
        URL originalUrl = new URL("http://example.net");
        URL urlFromUrl = UriConversions.toURL(originalUrl, mockConverter);
        assertNotNull("URL conversion from URL should not be null", urlFromUrl);
        // The contract of UriConversions is to return the same URL instance when possible.
        // If the implementation creates a new instance, equality is still sufficient.
        assertTrue("Returned URL should be the same instance or equal to the original",
                urlFromUrl == originalUrl || urlFromUrl.equals(originalUrl));

        // 3. Convert a null value – expected to return null (common behaviour for conversion utilities)
        URL urlFromNull = UriConversions.toURL(null, mockConverter);
        assertNull("URL conversion from null should return null", urlFromNull);

        // 4. Verify that an unsupported type (e.g., String) yields null rather than throwing
        String stringUrl = "http://example.com";
        URL urlFromString = UriConversions.toURL(stringUrl, mockConverter);
        assertNull("URL conversion from an unsupported type (String) should return null", urlFromString);
    }
}
