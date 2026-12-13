package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.MalformedURLException;
import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toURL_39_STest {

    // Simple POJO used to force the Converter path
    private static class Dummy {}

    @Test
    public void testToURL() throws MalformedURLException {
        // ------------------------------------------------------------
        // 1) Convert a String – should produce a URL without invoking the Converter
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String urlString = "http://example.com/path?query=123";

        URL fromString = MapConversions.toURL(urlString, mockConverter);
        assertThat(fromString, is(new URL(urlString)));

        // No interaction with the mock – the method should have handled the String itself
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2) Convert a URL instance – should return the same instance, again without using the Converter
        // ------------------------------------------------------------
        URL originalUrl = new URL("https://cedarsoftware.com");
        URL fromUrl = MapConversions.toURL(originalUrl, mockConverter);
        assertSame("When the source is already a URL the same instance must be returned", originalUrl, fromUrl);
        // Still no interaction
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 3) Convert an arbitrary object – the Converter must be called
        // ------------------------------------------------------------
        Dummy dummy = new Dummy();
        URL expectedUrl = new URL("http://converted.by.converter/");
        Mockito.when(mockConverter.convert(dummy, URL.class)).thenReturn(expectedUrl);

        URL fromDummy = MapConversions.toURL(dummy, mockConverter);
        assertSame("The Converter's result must be returned unchanged", expectedUrl, fromDummy);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, URL.class);
    }
}
