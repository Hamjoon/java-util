package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URI;
import java.net.URISyntaxException;

public class UrlConversions_toURI_2_SBTest {

    @Test
    public void testToURI() throws Exception {
        // ----- happy path ----------------------------------------------------
        URL goodUrl = new URL("http://example.com/path?query=1");
        URI expected = goodUrl.toURI();                     // the correct conversion
        URI actual = UrlConversions.toURI(goodUrl, null);   // method under test
        assertEquals("The URI returned by UrlConversions.toURI should match URL.toURI()", expected, actual);

        // ----- error path ----------------------------------------------------
        // URL that will cause URL.toURI() to throw a URISyntaxException
        URL badUrl = new URL("http://example.com/invalid|path");
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> UrlConversions.toURI(badUrl, null));

        // Verify that the cause of the IllegalArgumentException is a URISyntaxException
        assertTrue("Cause should be a URISyntaxException",
                thrown.getCause() instanceof URISyntaxException);
        assertTrue("Exception message should contain the original URL",
                thrown.getMessage().contains(badUrl.toString()));
    }
}
