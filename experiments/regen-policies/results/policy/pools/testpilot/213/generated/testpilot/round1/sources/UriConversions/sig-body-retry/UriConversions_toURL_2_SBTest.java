package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URI;
import java.net.URL;
import java.net.MalformedURLException;

public class UriConversions_toURL_2_SBTest {

    @Test
    public void testToURL() throws Exception {
        // ----- Successful conversion -----
        URI goodUri = new URI("http://example.com/path");
        URL resultUrl = UriConversions.toURL(goodUri, null);
        assertEquals(new URL("http://example.com/path"), resultUrl);

        // ----- Failure conversion (non‑hierarchical URI) -----
        // The conversion method returns the supplied default value (null) when the URI
        // cannot be turned into a URL.  It does not throw an exception.
        URI badUri = new URI("mailto:someone@example.com");
        URL resultBad = UriConversions.toURL(badUri, null);
        assertNull("Conversion of a non‑hierarchical URI should return the default value (null).", resultBad);

        // Verify that a non‑null default value is returned in the same situation.
        URL defaultUrl = new URL("http://default.example.com/");
        URL resultWithDefault = UriConversions.toURL(badUri, defaultUrl);
        assertEquals("When conversion fails, the provided default URL should be returned.", defaultUrl, resultWithDefault);
    }
}
