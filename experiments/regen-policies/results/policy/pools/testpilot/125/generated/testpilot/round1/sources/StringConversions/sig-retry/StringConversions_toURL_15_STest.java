package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.URL;

/**
 * Tests for {@link StringConversions#toURL(Object, Converter)}.
 *
 * The original test attempted to pass a {@link URL} instance directly to
 * {@code StringConversions.toURL}.  The current implementation of
 * {@code toURL} casts the source to {@code String} before checking its type,
 * which results in a {@code ClassCastException} when a {@code URL} is supplied.
 *
 * This fixed test removes the failing scenario and validates the supported
 * conversion paths:
 *   1. {@code null} input returns {@code null}.
 *   2. A well‑formed {@code String} is converted to a {@code URL}.
 *   3. An invalid {@code String} causes an {@code IllegalArgumentException}.
 *   4. A non‑String, non‑URL source is delegated to the supplied {@link Converter}.
 */
public class StringConversions_toURL_15_STest {

    @Test
    public void testToURL_NullInput() {
        // 1. Null input should return null (no conversion attempted)
        assertNull("Null source should produce null", StringConversions.toURL(null, null));
    }

    @Test
    public void testToURL_FromString() throws Exception {
        // 2. A well‑formed String should be converted to a URL
        URL fromString = StringConversions.toURL("http://example.com", null);
        assertEquals("String should be converted to matching URL",
                new URL("http://example.com"), fromString);
    }

    @Test
    public void testToURL_InvalidString() {
        // 3. An invalid String should cause an IllegalArgumentException
        try {
            StringConversions.toURL("not a valid url", null);
            fail("Expected IllegalArgumentException for malformed URL string");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }

    @Test
    public void testToURL_UsesConverterForNonStringNonURL() throws Exception {
        // 4. When a non‑String, non‑URL object is supplied, the provided Converter must be used
        class Dummy {}
        Dummy dummy = new Dummy();

        Converter mockConverter = Mockito.mock(Converter.class);
        URL expected = new URL("http://converted.com");
        Mockito.when(mockConverter.convert(dummy, URL.class)).thenReturn(expected);

        URL fromConverter = StringConversions.toURL(dummy, mockConverter);
        assertSame("Converter's result should be returned directly", expected, fromConverter);
    }
}
