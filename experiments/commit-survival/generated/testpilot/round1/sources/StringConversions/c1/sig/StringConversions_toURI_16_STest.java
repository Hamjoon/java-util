package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URI;

/**
 * Tests for {@link StringConversions#toURI(Object, Converter)}.
 */
public class StringConversions_toURI_16_STest {

    @Test
    public void testToURI() throws Exception {
        // Arrange – a mock Converter that will be consulted only for non‑String / non‑URI inputs
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer intInput = 42;
        URI convertedFromInt = new URI("http://converted-from-int.com");
        Mockito.when(mockConverter.convert(Mockito.eq(intInput), Mockito.eq(URI.class)))
               .thenReturn(convertedFromInt);

        // 1. Null input should yield null (converter must not be invoked)
        assertNull("Null source should return null", StringConversions.toURI(null, mockConverter));

        // 2. String input should be parsed directly into a URI
        String urlString = "http://example.com/path?query=1";
        URI expectedFromString = new URI(urlString);
        URI actualFromString = StringConversions.toURI(urlString, mockConverter);
        assertEquals("String should be converted to the correct URI", expectedFromString, actualFromString);

        // 3. Already‑a‑URI input should be returned unchanged (same instance)
        URI originalUri = new URI(urlString);
        URI actualFromUri = StringConversions.toURI(originalUri, mockConverter);
        assertSame("If the source is already a URI, the same instance should be returned", originalUri, actualFromUri);

        // 4. Non‑String, non‑URI input should be delegated to the Converter
        URI actualFromInt = StringConversions.toURI(intInput, mockConverter);
        assertEquals("Converter should be used for unsupported types", convertedFromInt, actualFromInt);

        // Verify that the mock was called exactly once for the Integer case and never for the others
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(intInput), Mockito.eq(URI.class));
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
