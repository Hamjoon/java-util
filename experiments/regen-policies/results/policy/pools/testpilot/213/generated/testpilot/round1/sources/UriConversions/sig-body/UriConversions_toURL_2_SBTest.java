package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.instanceOf;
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
        URI badUri = new URI("mailto:someone@example.com");
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> UriConversions.toURL(badUri, null));

        // Verify the exception message and cause
        assertThat(thrown.getMessage(), Matchers.containsString("Unable to convert URI to URL"));
        assertThat(thrown.getCause(), instanceOf(MalformedURLException.class));
    }
}
