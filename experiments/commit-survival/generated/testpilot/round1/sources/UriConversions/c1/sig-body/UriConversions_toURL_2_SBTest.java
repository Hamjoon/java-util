package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.net.MalformedURLException;

/**
 * Tests for {@link UriConversions#toURL(Object, Converter)}.
 */
public class UriConversions_toURL_2_SBTest {

    @Test
    public void testToURL() throws Exception {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Successful conversion ----
        URI goodUri = new URI("http://example.com");
        URL expectedUrl = new URL("http://example.com");

        URL actualUrl = UriConversions.toURL(goodUri, mockConverter);
        assertEquals("The URL produced from a valid URI should match the expected URL.", expectedUrl, actualUrl);

        // ---- Failure conversion (illegal scheme) ----
        URI badUri = new URI("mailto:someone@example.com");

        try {
            UriConversions.toURL(badUri, mockConverter);
            fail("Expected IllegalArgumentException when converting a URI that cannot be turned into a URL.");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a MalformedURLException
            assertThat("Cause of the exception should be a MalformedURLException",
                    e.getCause(), Matchers.instanceOf(MalformedURLException.class));
            // Optional: check the message contains the original URI
            assertTrue(e.getMessage().contains(badUri.toString()));
        }
    }
}
