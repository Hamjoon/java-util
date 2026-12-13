package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URI;

public class StringConversions_toURI_16_STest {

    @Test
    public void testToURI() throws Exception {
        // 1. Convert a String to a URI – the converter should not be used.
        String uriString = "http://example.com/path?query=1";
        URI fromString = StringConversions.toURI(uriString, null);
        assertEquals(new URI(uriString), fromString);

        // 2. Pass an already‑constructed URI – the same instance should be returned.
        URI original = new URI("https://test.com");
        URI fromUri = StringConversions.toURI(original, null);
        assertSame(original, fromUri);

        // 3. Pass a non‑String object – the supplied Converter must be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        URI expected = new URI("custom://value");
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(URI.class)))
               .thenReturn(expected);

        URI fromInt = StringConversions.toURI(123, mockConverter);
        assertSame(expected, fromInt);
        Mockito.verify(mockConverter).convert(123, URI.class);
    }
}
