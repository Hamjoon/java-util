package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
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
 * Tests for {@link StringConversions#toURL(Object, Converter)}.
 */
public class StringConversions_toURL_15_STest {

    @Test
    public void testToURL() throws Exception {
        // 1. Simple String conversion – should produce the same URL.
        String urlString = "http://example.com/path?query=1";
        URL expectedFromString = new URL(urlString);
        URL actualFromString = StringConversions.toURL(urlString, null);
        assertEquals("String should be converted to URL", expectedFromString, actualFromString);

        // 2. java.net.URI conversion – should be turned into a URL.
        URI uri = new URI("https://cedarsoftware.com/");
        URL expectedFromUri = uri.toURL();
        URL actualFromUri = StringConversions.toURL(uri, null);
        assertEquals("URI should be converted to URL", expectedFromUri, actualFromUri);

        // 3. java.io.File conversion – should become a file: URL.
        File file = new File("src/test/resources");
        URL expectedFromFile = file.toURI().toURL();
        URL actualFromFile = StringConversions.toURL(file, null);
        assertEquals("File should be converted to URL", expectedFromFile, actualFromFile);

        // 4. Custom object conversion using a mocked Converter.
        Object customObj = new Object();
        URL customUrl = new URL("http://custom.object/");
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, URL.class)).thenReturn(customUrl);

        URL actualFromCustom = StringConversions.toURL(customObj, mockConverter);
        assertEquals("Mocked converter should supply the URL", customUrl, actualFromCustom);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, URL.class);

        // 5. Null input should return null (regardless of converter).
        assertNull("Null input must yield null", StringConversions.toURL(null, null));
        assertNull("Null input must yield null even with a converter", StringConversions.toURL(null, mockConverter));
    }
}
