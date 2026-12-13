package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toInstant(Object, Converter)}.
 *
 * The {@code toInstant} method expects the source object to be a {@link Map}
 * (or a value that can be extracted from a map).  The original test passed raw
 * values (e.g., {@link Date}) which caused a {@code ClassCastException}
 * because the implementation casts the source to {@code Map} before inspecting
 * its contents.  This fixed test wraps each source value in a map with the key
 * {@code "value"} – the key used by {@code MapConversions} to locate the actual
 * value to convert.
 */
public class MapConversions_toInstant_34_STest {

    @Test
    public void testToInstant() {
        // Create a mock Converter – the method under test should not need to invoke it for the
        // supported source types we are exercising.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Helper to build a map with a single entry "value" -> source
        java.util.function.Function<Object, Map<String, Object>> mapOf = v -> {
            Map<String, Object> m = new HashMap<>();
            m.put("value", v);
            return m;
        };

        // 1. java.util.Date → Instant
        Date date = new Date(1609459200123L); // 2021‑01‑01T00:00:00.123Z
        Instant expectedFromDate = date.toInstant();
        assertEquals("Date should be converted to its Instant representation",
                expectedFromDate, MapConversions.toInstant(mapOf.apply(date), mockConverter));

        // 2. Long epoch‑millis → Instant
        Long epochMillis = 1609459200123L;
        Instant expectedFromLong = Instant.ofEpochMilli(epochMillis);
        assertEquals("Long epoch‑millis should be converted to Instant.ofEpochMilli",
                expectedFromLong, MapConversions.toInstant(mapOf.apply(epochMillis), mockConverter));

        // 3. ISO‑8601 String → Instant
        String isoString = "2021-01-01T00:00:00.123Z";
        Instant expectedFromString = Instant.parse(isoString);
        assertEquals("ISO‑8601 string should be parsed to the correct Instant",
                expectedFromString, MapConversions.toInstant(mapOf.apply(isoString), mockConverter));

        // 4. Already an Instant → same instance (or equal)
        Instant now = Instant.now();
        // The implementation may return the same instance or an equal one; we check equality.
        assertEquals("If the source is already an Instant, the same value should be returned",
                now, MapConversions.toInstant(mapOf.apply(now), mockConverter));

        // 5. Null input → null result
        assertNull("Null input should result in null output",
                MapConversions.toInstant(null, mockConverter));
    }
}
