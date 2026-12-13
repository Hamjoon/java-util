package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;

public class MapConversions_toURL_41_SBTest {

    @Test
    public void testToURL() throws Exception {
        // Arrange – create a Converter with default options
        Converter converter = new Converter(new ConverterOptions());

        // Act & Assert: null input should yield null output
        assertNull("Converting null should return null", MapConversions.toURL(null, converter));

        // Act & Assert: a well‑formed String should be converted to a URL
        String urlString = "http://example.com";
        URL expected = new URL(urlString);
        URL actualFromString = MapConversions.toURL(urlString, converter);
        assertEquals("String should be converted to the correct URL", expected, actualFromString);

        // Act & Assert: an existing URL should be returned unchanged (or equal)
        URL actualFromURL = MapConversions.toURL(expected, converter);
        assertEquals("Passing a URL should return an equal URL", expected, actualFromURL);
    }
}
