package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UriConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.net.URL;
import java.net.MalformedURLException;

import org.mockito.Mockito;

/**
 * Tests for {@link UriConversions#toURL(Object, Converter)}.
 */
public class UriConversions_toURL_2_SBTest {

    @Test
    public void testToURL() throws Exception {
        // -------------------------------------------------
        // 1. Successful conversion of a well‑formed URI
        // -------------------------------------------------
        URI goodUri = new URI("http://example.com/path?query=1#frag");
        Converter dummyConverter = Mockito.mock(Converter.class); // not used by the method
        URL resultUrl = UriConversions.toURL(goodUri, dummyConverter);
        assertThat(resultUrl, is(new URL("http://example.com/path?query=1#frag")));

        // -------------------------------------------------
        // 2. Conversion of a non‑hierarchical URI should wrap the
        //    MalformedURLException in an IllegalArgumentException
        // -------------------------------------------------
        URI badUri = new URI("mailto:someone@example.com");
        try {
            UriConversions.toURL(badUri, dummyConverter);
            fail("Expected IllegalArgumentException for non‑hierarchical URI");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to convert URI to URL"));
            assertThat(e.getCause(), instanceOf(MalformedURLException.class));
        }

        // -------------------------------------------------
        // 3. Passing an object that is not a URI should result in a
        //    ClassCastException (the method casts without checking)
        // -------------------------------------------------
        Object notAUri = "just a string";
        try {
            UriConversions.toURL(notAUri, dummyConverter);
            fail("Expected ClassCastException when input is not a URI");
        } catch (ClassCastException expected) {
            // expected – nothing to assert further
        }
    }
}
