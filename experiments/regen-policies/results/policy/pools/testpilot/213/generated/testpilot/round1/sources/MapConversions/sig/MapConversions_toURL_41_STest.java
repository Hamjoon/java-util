package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;

public class MapConversions_toURL_41_STest {

    @Test
    public void testToURL() throws Exception {
        // -----------------------------------------------------------------
        // 1. When the source object is already a URL, the same instance is
        //    returned and the Converter is never consulted.
        // -----------------------------------------------------------------
        URL originalUrl = new URL("http://already.url/");
        Converter urlMock = Mockito.mock(Converter.class);
        URL resultUrl = MapConversions.toURL(originalUrl, urlMock);
        assertSame("Should return the original URL instance unchanged", originalUrl, resultUrl);
        // No interaction with the mock is expected because the method should short‑circuit.
        Mockito.verifyZeroInteractions(urlMock);

        // -----------------------------------------------------------------
        // 2. When the source object is not a URL, the method must delegate to
        //    the supplied Converter.  We verify that the delegate is called
        //    with the correct arguments and that its return value is passed
        //    through unchanged.
        // -----------------------------------------------------------------
        Object customSource = new Object();
        Converter customMock = Mockito.mock(Converter.class);
        URL expectedUrl = new URL("http://converted.by.mock/");
        Mockito.when(customMock.convert(customSource, URL.class)).thenReturn(expectedUrl);

        URL converted = MapConversions.toURL(customSource, customMock);
        assertSame("The URL returned by the mock converter must be returned unchanged",
                expectedUrl, converted);
        Mockito.verify(customMock).convert(customSource, URL.class);
        Mockito.verifyNoMoreInteractions(customMock);
    }
}
