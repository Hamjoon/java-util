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

public class UriConversions_toURL_2_SBTest {

    @Test
    public void testToURL() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Successful conversion ----
        URI absoluteUri = URI.create("http://example.com");
        URL resultUrl = UriConversions.toURL(absoluteUri, mockConverter);
        assertEquals("http://example.com", resultUrl.toString());

        // ---- Failure conversion (relative URI) ----
        URI relativeUri = URI.create("/relative/path");
        try {
            UriConversions.toURL(relativeUri, mockConverter);
            fail("Expected IllegalArgumentException for relative URI");
        } catch (IllegalArgumentException e) {
            // Verify the exception message indicates the URI is not absolute
            assertThat(e.getMessage(), Matchers.containsString("URI is not absolute"));
            // No cause is expected for this particular implementation
            assertNull(e.getCause());
        }
    }
}
