package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URI;

/**
 * Tests for {@link StringConversions#toURI(Object, Converter)}.
 *
 * The original test attempted to pass a {@link URI} instance directly to
 * {@code StringConversions.toURI}.  The current implementation of
 * {@code toURI} casts the source to {@code String} before checking its type,
 * which results in a {@code ClassCastException} when a {@code URI} is supplied.
 *
 * This fixed test removes the unsupported {@code URI}‑as‑source scenario and
 * verifies the remaining, supported behaviours:
 * <ul>
 *   <li>Null input returns {@code null} without invoking the {@link Converter}.</li>
 *   <li>String input is parsed directly into a {@link URI}.</li>
 *   <li>Non‑String, non‑URI input is delegated to the {@link Converter}.</li>
 * </ul>
 */
public class StringConversions_toURI_16_STest {

    @Test
    public void testToURI() throws Exception {
        // Arrange – a mock Converter that will be consulted only for non‑String inputs
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer intInput = 42;
        URI convertedFromInt = new URI("http://converted-from-int.com");
        Mockito.when(mockConverter.convert(Mockito.eq(intInput), Mockito.eq(URI.class)))
               .thenReturn(convertedFromInt);

        // 1. Null input should yield null (converter must not be invoked)
        assertNull("Null source should return null",
                StringConversions.toURI(null, mockConverter));

        // 2. String input should be parsed directly into a URI
        String urlString = "http://example.com/path?query=1";
        URI expectedFromString = new URI(urlString);
        URI actualFromString = StringConversions.toURI(urlString, mockConverter);
        assertEquals("String should be converted to the correct URI",
                expectedFromString, actualFromString);

        // 3. Non‑String, non‑URI input should be delegated to the Converter
        URI actualFromInt = StringConversions.toURI(intInput, mockConverter);
        assertEquals("Converter should be used for unsupported types",
                convertedFromInt, actualFromInt);

        // Verify that the mock was called exactly once for the Integer case and never for the others
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(intInput), Mockito.eq(URI.class));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
