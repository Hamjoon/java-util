package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBoolean(Object, Converter)}.
 */
public class MapConversions_toBoolean_8_STest {

    @Test
    public void testToBoolean() {
        // null input should return null
        assertNull(MapConversions.toBoolean(null, null));

        // Boolean values are returned unchanged
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(Boolean.TRUE, null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(Boolean.FALSE, null));

        // String values (case‑insensitive)
        assertEquals(Boolean.TRUE, MapConversions.toBoolean("true", null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("false", null));
        assertEquals(Boolean.TRUE, MapConversions.toBoolean("TRUE", null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("FALSE", null));
        assertEquals(Boolean.TRUE, MapConversions.toBoolean("yes", null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("no", null));
        assertEquals(Boolean.TRUE, MapConversions.toBoolean("1", null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("0", null));

        // Numeric values
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(1, null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(0, null));
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(42L, null));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(0.0, null));

        // When the source type is not directly convertible, the supplied Converter is used.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();

        // The Converter API is convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(customObject, Boolean.class)).thenReturn(Boolean.TRUE);
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(customObject, mockConverter));

        // Verify that the mock was actually invoked with the correct arguments.
        Mockito.verify(mockConverter).convert(customObject, Boolean.class);
    }
}
