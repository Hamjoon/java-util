package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.net.URI;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toURI(Object, Converter)}.
 */
public class MapConversions_toURI_41_STest {

    @Test
    public void testToURI() throws Exception {
        // -----------------------------------------------------------------
        // 1) Verify that a null source returns null (no conversion attempted)
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull("null input should produce null output", MapConversions.toURI(null, mockConverter));
        // In newer Mockito versions the method is verifyNoInteractions
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2) Verify that a String is converted directly to a URI (no converter call)
        // -----------------------------------------------------------------
        String urlString = "http://example.com/path?query=1";
        URI expectedFromString = new URI(urlString);
        URI actualFromString = MapConversions.toURI(urlString, mockConverter);
        assertEquals("String should be parsed into a URI", expectedFromString, actualFromString);
        // The mock converter must not have been invoked for the String case
        Mockito.verifyNoMoreInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 3) Verify that a non‑String object is delegated to the supplied Converter
        // -----------------------------------------------------------------
        Integer sourceInt = 42;
        URI expectedFromInt = new URI("http://generated/42");
        // configure mock: when convert(Integer, URI.class) is called, return expectedFromInt
        Mockito.when(mockConverter.convert(sourceInt, URI.class)).thenReturn(expectedFromInt);

        URI actualFromInt = MapConversions.toURI(sourceInt, mockConverter);
        assertSame("Converter result should be returned unchanged", expectedFromInt, actualFromInt);
        // ensure the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceInt, URI.class);
    }
}
