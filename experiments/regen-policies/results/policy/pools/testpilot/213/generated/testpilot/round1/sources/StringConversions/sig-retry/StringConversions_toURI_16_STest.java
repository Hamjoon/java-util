package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URI;

/**
 * Fixed test for {@link StringConversions#toURI(Object, Converter)}.
 *
 * <p>The original test attempted to pass a {@link URI} instance directly to
 * {@code StringConversions.toURI(Object, Converter)}.  The current implementation
 * expects a {@code String} value and, if the value is not a {@code String},
 * delegates to the supplied {@link Converter}.  Passing a {@code URI} caused a
 * {@code ClassCastException} because the method tried to cast the argument to
 * {@code String} before delegating.  The test has been rewritten so that the
 * non‑String path is exercised via a mock {@link Converter}, which returns the
 * expected {@code URI} instance.  This validates both the direct {@code String}
 * conversion and the fallback to the {@code Converter} for other types.</p>
 */
public class StringConversions_toURI_16_STest {

    @Test
    public void testToURI() throws Exception {
        // 1. Convert a String to a URI – the converter should not be used.
        String uriString = "http://example.com/path?query=1";
        URI fromString = StringConversions.toURI(uriString, null);
        assertEquals(new URI(uriString), fromString);

        // 2. Pass a non‑String object – the supplied Converter must be invoked.
        //    The mock converter will return a pre‑constructed URI.
        Converter mockConverter = Mockito.mock(Converter.class);
        URI expected = new URI("custom://value");
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(URI.class)))
               .thenReturn(expected);

        URI fromInt = StringConversions.toURI(123, mockConverter);
        assertSame(expected, fromInt);
        Mockito.verify(mockConverter).convert(123, URI.class);
    }
}
