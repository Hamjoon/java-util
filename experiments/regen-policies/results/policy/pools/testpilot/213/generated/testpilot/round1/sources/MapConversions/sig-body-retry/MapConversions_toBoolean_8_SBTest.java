package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toBoolean(Object, Converter)}.
 *
 * The {@code MapConversions.toBoolean} method is designed to work with a {@code Map}
 * that contains a Boolean‑compatible value under one of several well‑known keys.
 * It first attempts to convert the extracted value using the supplied {@link Converter};
 * if the converter returns {@code null} it falls back to its own handling (e.g. numeric
 * zero → {@code false}, non‑zero → {@code true}).
 *
 * The original test tried to pass raw {@code Boolean}, {@code String} and numeric
 * values directly to the method, which caused a {@code ClassCastException} because
 * the implementation casts the first argument to {@code Map}.  This fixed version
 * only supplies {@code Map} instances and verifies the conversion logic.
 */
public class MapConversions_toBoolean_8_SBTest {

    @Test
    public void testToBoolean_WithMapsAndMockConverter() {
        // --------------------------------------------------------------------
        // 1. Prepare a mock Converter that knows how to turn Strings into Booleans.
        //    For any non‑String argument it returns null, forcing the method to
        //    use its own fallback logic.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Boolean.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return (arg instanceof String) ? Boolean.valueOf((String) arg) : null;
               });

        // --------------------------------------------------------------------
        // 2. Map with the primary key "value" containing a String "true".
        //    The mock converter will turn it into Boolean.TRUE.
        // --------------------------------------------------------------------
        Map<String, Object> map1 = new HashMap<>();
        map1.put("value", "true");
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(map1, mockConverter));

        // --------------------------------------------------------------------
        // 3. Map with an alternative key "bool" containing a String "false".
        //    The mock converter will turn it into Boolean.FALSE.
        // --------------------------------------------------------------------
        Map<String, Object> map2 = new HashMap<>();
        map2.put("bool", "false");
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(map2, mockConverter));

        // --------------------------------------------------------------------
        // 4. Map with a numeric value (zero).  The mock returns null, so the
        //    method should apply its numeric rule: zero → false.
        // --------------------------------------------------------------------
        Map<String, Object> map3 = new HashMap<>();
        map3.put("value", Integer.valueOf(0));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(map3, mockConverter));

        // --------------------------------------------------------------------
        // 5. Map with a numeric value (non‑zero).  Again the mock returns null,
        //    and the fallback rule yields true.
        // --------------------------------------------------------------------
        Map<String, Object> map4 = new HashMap<>();
        map4.put("value", Long.valueOf(42L));
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(map4, mockConverter));

        // --------------------------------------------------------------------
        // 6. Map with an unknown key – the method cannot locate a candidate
        //    value, so it returns null.
        // --------------------------------------------------------------------
        Map<String, Object> map5 = new HashMap<>();
        map5.put("unknown", "true");
        assertNull(MapConversions.toBoolean(map5, mockConverter));

        // --------------------------------------------------------------------
        // 7. Null map – should also result in null.
        // --------------------------------------------------------------------
        assertNull(MapConversions.toBoolean(null, mockConverter));
    }
}
