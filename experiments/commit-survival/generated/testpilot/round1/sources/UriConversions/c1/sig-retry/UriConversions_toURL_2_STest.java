package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.net.URI;
import java.net.URL;

import org.mockito.Mockito;

/**
 * Tests for {@link UriConversions#toURL(Object, Converter)}.
 */
public class UriConversions_toURL_2_STest {

    @Test
    public void testToURL() throws Exception {
        // -----------------------------------------------------------------
        // 1. Convert a plain String to URL – the conversion is delegated to the
        //    supplied Converter because UriConversions does not handle raw Strings.
        // -----------------------------------------------------------------
        String urlString = "http://example.com/path?query=1";

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        URL expectedFromString = new URL(urlString);
        Mockito.when(mockConverter.convert(urlString, URL.class)).thenReturn(expectedFromString);

        URL fromString = UriConversions.toURL(urlString, mockConverter);
        assertEquals("String should be converted via the supplied Converter", expectedFromString, fromString);
        Mockito.verify(mockConverter).convert(urlString, URL.class);

        // -----------------------------------------------------------------
        // 2. Convert a java.net.URI to URL – UriConversions handles URI directly.
        // -----------------------------------------------------------------
        URI uri = new URI(urlString);
        URL fromUri = UriConversions.toURL(uri, null);
        assertEquals("URI should be converted directly to URL", new URL(urlString), fromUri);

        // -----------------------------------------------------------------
        // 3. Convert a java.io.File to URL (file: scheme) – handled directly.
        // -----------------------------------------------------------------
        File file = new File("test.txt");
        URL fromFile = UriConversions.toURL(file, null);
        assertEquals("File should be converted to its file: URL", file.toURI().toURL(), fromFile);

        // -----------------------------------------------------------------
        // 4. Pass an already‑a URL – should be returned unchanged (same instance).
        // -----------------------------------------------------------------
        URL originalUrl = new URL(urlString);
        URL fromUrl = UriConversions.toURL(originalUrl, null);
        assertSame("When the source is already a URL the same instance should be returned",
                originalUrl, fromUrl);

        // -----------------------------------------------------------------
        // 5. Use a custom object that requires the supplied Converter to perform the conversion.
        // -----------------------------------------------------------------
        class Dummy {}
        Dummy dummy = new Dummy();

        @SuppressWarnings("unchecked")
        Converter mockConverter2 = Mockito.mock(Converter.class);
        URL convertedUrl = new URL("http://converted.com");
        Mockito.when(mockConverter2.convert(dummy, URL.class)).thenReturn(convertedUrl);

        URL fromDummy = UriConversions.toURL(dummy, mockConverter2);
        assertEquals("Converter should be used for unknown types", convertedUrl, fromDummy);
        // Verify that the mock was indeed called
        Mockito.verify(mockConverter2).convert(dummy, URL.class);
    }
}
