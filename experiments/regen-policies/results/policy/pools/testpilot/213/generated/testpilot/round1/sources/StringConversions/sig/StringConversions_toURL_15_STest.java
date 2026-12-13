package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class StringConversions_toURL_15_STest {

    @Test
    public void testToURL() throws Exception {
        // -----------------------------------------------------------------
        // 1. When the source object is already a URL, the same instance is returned.
        // -----------------------------------------------------------------
        URL original = new URL("http://example.com");
        URL fromUrl = StringConversions.toURL(original, null);
        assertSame("A URL input should be returned unchanged", original, fromUrl);

        // -----------------------------------------------------------------
        // 2. When the source object is a well‑formed String, it is converted to a URL.
        // -----------------------------------------------------------------
        String urlString = "http://example.com/path?query=123";
        URL fromString = StringConversions.toURL(urlString, null);
        assertNotNull("Conversion from a valid String should not return null", fromString);
        assertEquals("The URL string representation must match the input", urlString, fromString.toString());

        // -----------------------------------------------------------------
        // 3. When the source object is of another type (e.g., File) the supplied
        //    Converter is delegated to. The mock verifies that the conversion
        //    request is made with the correct arguments.
        // -----------------------------------------------------------------
        File file = new File("dummy.txt");
        Converter mockConverter = Mockito.mock(Converter.class);
        URL expectedFromFile = new URL("file:/tmp/dummy.txt");
        Mockito.when(mockConverter.convert(file, URL.class)).thenReturn(expectedFromFile);

        URL fromFile = StringConversions.toURL(file, mockConverter);
        assertEquals("The URL returned by the mock converter must be propagated", expectedFromFile, fromFile);
        Mockito.verify(mockConverter).convert(file, URL.class);
    }
}
