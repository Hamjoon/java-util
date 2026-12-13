package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URI;
import java.net.URISyntaxException;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toURI(Object, Converter)}.
 */
public class StringConversions_toURI_16_STest {

    @Test
    public void testToURI() throws URISyntaxException {
        // 1. Null input should return null.
        assertNull(StringConversions.toURI(null, null));

        // 2. Input already a URI should be returned unchanged (or equal) when a converter is supplied.
        //    The buggy implementation casts the source to String before checking its type,
        //    so we provide a mock converter that returns the URI's string representation.
        URI original = new URI("http://example.com/path");
        Converter mockConverterForURI = Mockito.mock(Converter.class);
        Mockito.when(mockConverterForURI.convert(Mockito.eq(original), Mockito.eq(String.class)))
               .thenReturn(original.toString());

        URI result = StringConversions.toURI(original, mockConverterForURI);
        assertEquals("When the source is a URI the resulting URI should be equal to the original",
                     original, result);
        Mockito.verify(mockConverterForURI).convert(original, String.class);

        // 3. Valid String input should be converted to a URI.
        String uriString = "https://www.google.com/search?q=cedar";
        URI expected = new URI(uriString);
        URI fromString = StringConversions.toURI(uriString, null);
        assertEquals("String should be converted to the correct URI", expected, fromString);

        // 4. Invalid String input should cause an IllegalArgumentException.
        String badUri = "http://[invalid address]";
        try {
            StringConversions.toURI(badUri, null);
            fail("Expected IllegalArgumentException for malformed URI string");
        } catch (IllegalArgumentException e) {
            // expected – the message should contain the original bad string.
            assertTrue(e.getMessage().contains(badUri));
        }

        // 5. Non‑String, non‑URI input should be delegated to the supplied Converter.
        //    The mock converter will return a well‑formed URI string for the given object.
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer source = 12345;
        String convertedString = "http://example.com/id/12345";
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(String.class)))
               .thenReturn(convertedString);

        URI fromConverted = StringConversions.toURI(source, mockConverter);
        assertEquals("Converter‑provided string should be turned into the correct URI",
                     new URI(convertedString), fromConverted);

        // Verify that the mock was actually invoked.
        Mockito.verify(mockConverter).convert(source, String.class);
    }
}
