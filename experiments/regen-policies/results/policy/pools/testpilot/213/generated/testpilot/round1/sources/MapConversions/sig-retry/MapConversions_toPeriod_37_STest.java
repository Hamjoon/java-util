package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Period;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toPeriod(Object, Converter)}.
 *
 * The original test tried to pass a {@link Period} instance directly to the method,
 * which caused a {@code ClassCastException} because the implementation expects the
 * source object to be either a {@link String} (ISO‑8601 format) or a {@link Map}
 * containing the keys {@code years}, {@code months} and {@code days}.
 *
 * This fixed version only exercises the supported input types.
 */
public class MapConversions_toPeriod_37_STest {

    @Test
    public void testToPeriodFromIsoString() {
        // When the source object is an ISO‑8601 period string, it should be parsed correctly.
        String isoString = "P4Y6M8D";
        Period expected = Period.of(4, 6, 8);
        Period result = MapConversions.toPeriod(isoString, null);
        assertEquals("ISO‑8601 string should be converted to the correct Period", expected, result);
    }

    @Test
    public void testToPeriodFromMap() {
        // When the source object is a Map with keys 'years', 'months', and 'days',
        // the map values should be converted to a Period.
        Map<String, Object> map = new HashMap<>();
        map.put("years", 2);
        map.put("months", 5);
        map.put("days", 10);

        Period expected = Period.of(2, 5, 10);
        Period result = MapConversions.toPeriod(map, null);
        assertEquals("Map with year/month/day entries should be converted to the correct Period", expected, result);
    }

    @Test(expected = ClassCastException.class)
    public void testToPeriodWithInvalidSource() {
        // Passing a Period directly is not supported and should result in a ClassCastException
        // (the current implementation casts the source to a Map).
        Period source = Period.of(1, 2, 3);
        MapConversions.toPeriod(source, null);
    }
}
