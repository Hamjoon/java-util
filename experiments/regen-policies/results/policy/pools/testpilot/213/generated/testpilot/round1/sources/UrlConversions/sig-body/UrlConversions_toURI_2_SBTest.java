package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UrlConversions;
import org.junit.Test;
import org.junit.Assert;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.net.URL;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.MalformedURLException;

/**
 * Tests for {@link UrlConversions#toURI(Object, Converter)}.
 */
public class UrlConversions_toURI_2_SBTest {

    @Test
    public void testToURI() throws Exception {
        // Arrange – a normal URL that converts cleanly
        Converter mockConverter = Mockito.mock(Converter.class);
        URL goodUrl = new URL("http://example.com/path?query=1");
        URI expectedUri = goodUrl.toURI();

        // Act – successful conversion
        URI actualUri = UrlConversions.toURI(goodUrl, mockConverter);

        // Assert – the URI matches the one produced by URL.toURI()
        assertEquals("The converted URI should match URL.toURI()", expectedUri, actualUri);

        // Arrange – a URL whose toURI() throws a checked exception
        URL badUrl = new BadURL();

        // Act & Assert – the method should wrap the exception in IllegalArgumentException
        IllegalArgumentException thrown = Assert.assertThrows(
                IllegalArgumentException.class,
                () -> UrlConversions.toURI(badUrl, mockConverter));

        assertThat("Exception message should contain context information",
                thrown.getMessage(),
                Matchers.containsString("Unable to convert URL to URI"));
        assertThat("Cause should be the original URISyntaxException",
                thrown.getCause(),
                Matchers.instanceOf(URISyntaxException.class));
    }

    /**
     * A URL subclass that deliberately throws a URISyntaxException from {@code toURI()}.
     */
    private static class BadURL extends URL {
        BadURL() throws MalformedURLException {
            super("http://example.com");
        }

        @Override
        public URI toURI() throws URISyntaxException {
            throw new URISyntaxException("bad", "invalid URI");
        }
    }
}
