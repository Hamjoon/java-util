package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URI;
import java.net.URISyntaxException;

public class UrlConversions_toURI_2_SBTest {

    @Test
    public void testToURI() throws Exception {
        // ----- successful conversion -----
        URL goodUrl = new URL("http://example.com/");
        URI expectedUri = goodUrl.toURI();               // should succeed
        URI actualUri = UrlConversions.toURI(goodUrl, null);
        assertEquals("The URI returned should match the URL's own toURI()", expectedUri, actualUri);

        // ----- conversion that triggers an exception -----
        // The pipe character '|' is accepted by URL but not by URI, causing toURI() to throw URISyntaxException.
        URL badUrl = new URL("http://example.com/abc|def");
        try {
            UrlConversions.toURI(badUrl, null);
            fail("Expected IllegalArgumentException because URL.toURI() should throw URISyntaxException");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a URISyntaxException
            assertNotNull("Cause should not be null", e.getCause());
            assertTrue("Cause should be URISyntaxException",
                    e.getCause() instanceof URISyntaxException);
            // Optional: check the message contains the original URL
            assertTrue("Message should contain the original URL",
                    e.getMessage().contains(badUrl.toString()));
        }
    }
}
