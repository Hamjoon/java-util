package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toURI(Object, Converter)}.
 *
 * The original test attempted to pass a plain {@link String} and {@link URL} directly to
 * {@code MapConversions.toURI}.  The implementation of {@code toURI} expects the source
 * object to be a {@link Map} (or a type that can be treated as a map) and therefore
 * throws a {@code ClassCastException} when a plain {@code String} is supplied.
 *
 * This fixed test supplies a {@link Map} containing the value to be converted and
 * verifies that the conversion works for both a {@code String} and a {@code URL}.
 * It also checks that when the source is not a map, the method correctly delegates
 * to the provided {@link Converter}.
 */
public class MapConversions_toURI_41_STest {

    @Test
    public void testToURI_FromStringInMap() throws Exception {
        // Arrange – a map that holds the string representation of the URI
        String stringUrl = "http://example.com/test?query=1";
        Map<String, Object> map = new HashMap<>();
        map.put("value", stringUrl);               // the key used by MapConversions is "value"

        // Act
        URI result = MapConversions.toURI(map, null);

        // Assert
        assertEquals("The URI should be created from the string value in the map",
                     new URI(stringUrl), result);
    }

    @Test
    public void testToURI_FromURLInMap() throws Exception {
        // Arrange – a map that holds a URL instance
        URL url = new URL("https://example.org/");
        Map<String, Object> map = new HashMap<>();
        map.put("value", url);                     // the same "value" key is used for any object

        // Act
        URI result = MapConversions.toURI(map, null);

        // Assert
        assertEquals("The URI should be derived from the URL stored in the map",
                     url.toURI(), result);
    }

    @Test
    public void testToURI_DelegatesToConverterWhenNotMap() throws Exception {
        // Arrange – an object that is not a map; we expect the converter to be called
        Object customObject = new Object();
        URI expectedUri = new URI("ftp://example.net/file");

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, URI.class)).thenReturn(expectedUri);

        // Act
        URI result = MapConversions.toURI(customObject, mockConverter);

        // Assert
        assertSame("The Converter's result should be returned unchanged", expectedUri, result);
        Mockito.verify(mockConverter).convert(customObject, URI.class);
    }
}
