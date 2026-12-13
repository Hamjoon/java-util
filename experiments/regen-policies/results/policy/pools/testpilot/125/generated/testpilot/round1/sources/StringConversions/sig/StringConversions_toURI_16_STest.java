package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.net.URI;
import java.net.URISyntaxException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class StringConversions_toURI_16_STest {

    @Test
    public void testToURI() throws URISyntaxException {
        // 1. When the source is a String, it should be parsed into a URI.
        String uriString = "http://example.com/path?query=1";
        URI expectedFromString = new URI(uriString);
        URI resultFromString = StringConversions.toURI(uriString, null);
        assertThat("String should be converted to the correct URI", resultFromString, is(expectedFromString));

        // 2. When the source is already a URI, the same instance should be returned.
        URI originalUri = new URI("https://cedarsoftware.com");
        URI resultFromUri = StringConversions.toURI(originalUri, null);
        assertSame("When a URI is supplied, the same instance should be returned", originalUri, resultFromUri);

        // 3. When the source is an arbitrary object, the provided Converter must be used.
        //    We'll mock a Converter that knows how to convert an Integer to a URI.
        Converter mockConverter = mock(Converter.class);
        Integer sourceObject = 42;
        URI convertedUri = new URI("http://numbers.com/42");
        // Configure the mock to return the expected URI when asked to convert the Integer.
        when(mockConverter.convert(sourceObject, URI.class)).thenReturn(convertedUri);

        URI resultFromObject = StringConversions.toURI(sourceObject, mockConverter);
        assertThat("Converter should be invoked for non‑String, non‑URI objects", resultFromObject, is(convertedUri));
        // Verify that the mock was called exactly once with the correct arguments.
        verify(mockConverter, times(1)).convert(sourceObject, URI.class);
    }
}
