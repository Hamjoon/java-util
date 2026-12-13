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
        // ----- Direct conversion from a java.net.URL -----
        URL url = new URL("http://example.com/test/path?query=123");
        URI uriFromUrl = UrlConversions.toURI(url, null);
        assertEquals("URL should be converted to an equivalent URI", url.toURI(), uriFromUrl);

        // ----- Direct conversion from a CharSequence (String) -----
        String uriString = "https://example.org/abc/def?x=1&y=2";
        URI uriFromString = UrlConversions.toURI(uriString, null);
        assertEquals("String should be parsed into a URI", new URI(uriString), uriFromString);

        // ----- Fallback conversion using a supplied Converter for an unknown type -----
        Object unknown = new Object();
        URI expected = new URI("ftp://host.example.com/file.txt");
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, URI.class)).thenReturn(expected);

        URI uriFromUnknown = UrlConversions.toURI(unknown, mockConverter);
        assertSame("When the source type is not directly handled, the supplied Converter should be used",
                expected, uriFromUnknown);
    }
}
