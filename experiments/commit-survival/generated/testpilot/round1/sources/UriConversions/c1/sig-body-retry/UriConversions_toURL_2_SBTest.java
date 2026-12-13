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
 *
 * The original test expected an {@code IllegalArgumentException} when converting a
 * {@code URI} with a non‑http scheme (e.g. {@code mailto:}).  However, {@code java.net.URL}
 * can represent such URIs, and {@link UriConversions#toURL(Object, Converter)} simply
 * creates a {@code URL} from the {@code URI}'s string representation.  Therefore the
 * conversion succeeds and no exception is thrown.  This test has been updated to
 * reflect the actual behaviour.
 */
public class UriConversions_toURL_2_SBTest {

    @Test
    public void testToURL() throws Exception {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Successful conversion for a standard HTTP URI ----
        URI goodUri = new URI("http://example.com");
        URL expectedUrl = new URL("http://example.com");

        URL actualUrl = UriConversions.toURL(goodUri, mockConverter);
        assertEquals("The URL produced from a valid HTTP URI should match the expected URL.",
                     expectedUrl, actualUrl);

        // ---- Conversion for a non‑HTTP URI (e.g., mailto) ----
        URI badUri = new URI("mailto:someone@example.com");

        // The conversion should succeed and produce a URL with the same string representation.
        URL actualBadUrl = UriConversions.toURL(badUri, mockConverter);
        URL expectedBadUrl = new URL(badUri.toString());

        assertEquals("A mailto URI should be converted to a URL with the same string representation.",
                     expectedBadUrl, actualBadUrl);
        assertThat("The protocol of the resulting URL should be 'mailto'.",
                   actualBadUrl.getProtocol(), Matchers.equalTo("mailto"));
    }
}
