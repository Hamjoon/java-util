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
        // a mock Converter – used only for the “unknown” type case
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.eq("maybe"), Mockito.eq(Boolean.class)))
               .thenReturn(Boolean.TRUE);

        // direct Boolean values
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(Boolean.TRUE, mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(Boolean.FALSE, mock));

        // numeric values – zero is false, any other number is true
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(Integer.valueOf(0), mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(Integer.valueOf(42), mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(Long.valueOf(-7L), mock));

        // common textual representations (case‑insensitive)
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("true", mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("false", mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("YES", mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("no", mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("On", mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("off", mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("1", mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("0", mock));

        // null input should yield null (no conversion performed)
        assertNull(MapConversions.toBoolean(null, mock));

        // unknown type – should delegate to the supplied Converter
        assertEquals(Boolean.TRUE, MapConversions.toBoolean("maybe", mock));
        Mockito.verify(mock).convert("maybe", Boolean.class);
    }
}
