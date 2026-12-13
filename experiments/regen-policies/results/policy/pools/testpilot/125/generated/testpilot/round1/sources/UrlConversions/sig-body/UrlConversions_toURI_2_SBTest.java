package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.net.URISyntaxException;

/**
 * Tests for {@link UrlConversions#toURI(Object, Converter)}.
 */
public class UrlConversions_toURI_2_SBTest {

    @Test
    public void testToURI() throws Exception {
        // Arrange – a normal, well‑formed URL
        URL goodUrl = new URL("http://example.com/test");
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act – successful conversion
        URI result = UrlConversions.toURI(goodUrl, mockConverter);

        // Assert – the URI matches the expected value
        assertEquals(new URI("http://example.com/test"), result);

        // Arrange – a URL that will cause URL#toURI() to throw URISyntaxException
        // Spaces in the path are allowed in a URL but illegal in a URI, triggering the exception.
        URL badUrl = new URL("http://example.com/space in path");

        try {
            // Act – this should throw IllegalArgumentException
            UrlConversions.toURI(badUrl, mockConverter);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            // Assert – the exception message contains the expected text and the original URL
            assertThat(e.getMessage(), Matchers.containsString("Unable to convert URL to URI"));
            assertThat(e.getMessage(), Matchers.containsString(badUrl.toString()));

            // The cause should be a URISyntaxException
            assertTrue(e.getCause() instanceof URISyntaxException);
        }
    }
}
