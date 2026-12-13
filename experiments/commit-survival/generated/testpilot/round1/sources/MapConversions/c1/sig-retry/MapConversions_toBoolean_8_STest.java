package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toBoolean(Object, Converter)}.
 *
 * The {@code MapConversions.toBoolean} implementation expects the first argument to be a {@link Map}
 * that contains the value to be converted (the map may contain a single entry whose value is the
 * object to be interpreted as a {@code Boolean}).  The original test passed raw values directly,
 * which caused a {@code ClassCastException} because the method attempted to cast the argument to a
 * {@code Map}.  This fixed version wraps each test value in a map with the key {@code "value"} so
 * that the conversion logic can operate correctly.
 */
public class MapConversions_toBoolean_8_STest {

    /** Helper that creates a map with a single entry {@code "value" -> obj}. */
    private static Map<String, Object> wrap(Object obj) {
        Map<String, Object> map = new HashMap<>(1);
        map.put("value", obj);
        return map;
    }

    @Test
    public void testToBoolean() {
        // a mock Converter – used only for the “unknown” type case
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.eq("maybe"), Mockito.eq(Boolean.class)))
               .thenReturn(Boolean.TRUE);

        // direct Boolean values (wrapped in a map)
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(wrap(Boolean.TRUE), mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(wrap(Boolean.FALSE), mock));

        // numeric values – zero is false, any other number is true
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(wrap(Integer.valueOf(0)), mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(wrap(Integer.valueOf(42)), mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(wrap(Long.valueOf(-7L)), mock));

        // common textual representations (case‑insensitive)
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(wrap("true"), mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(wrap("false"), mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(wrap("YES"), mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(wrap("no"), mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(wrap("On"), mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(wrap("off"), mock));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(wrap("1"), mock));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(wrap("0"), mock));

        // null input should yield null (no conversion performed)
        assertNull(MapConversions.toBoolean(null, mock));

        // unknown type – should delegate to the supplied Converter
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(wrap("maybe"), mock));
        Mockito.verify(mock).convert("maybe", Boolean.class);
    }
}
