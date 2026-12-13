package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toOffsetDateTime(Object, Converter)}.
 *
 * The {@code toOffsetDateTime} implementation expects a {@link Map} representation of the
 * value to be converted.  The original test passed a {@link java.util.Date},
 * {@link String} and {@link OffsetDateTime} directly, which caused a
 * {@code ClassCastException} because the method casts the supplied object to a {@code Map}
 * before any type checks.  This test supplies the appropriate map structures that the
 * conversion logic can handle.
 */
public class MapConversions_toOffsetDateTime_27_STest {

    @Test
    public void testToOffsetDateTimeFromEpochSecondAndOffset() {
        // Mock Converter – not used by the current implementation but required by the signature
        Converter converter = Mockito.mock(Converter.class);

        // 1. Map containing epochSecond and offset
        Map<String, Object> epochMap = new HashMap<>();
        long epochSecond = 1609459200L; // 2021‑01‑01T00:00:00Z
        epochMap.put("epochSecond", epochSecond);
        epochMap.put("offset", "+00:00");

        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochSecond), ZoneOffset.UTC);
        OffsetDateTime actual = MapConversions.toOffsetDateTime(epochMap, converter);

        assertEquals("Map with epochSecond/offset should be converted correctly", expected, actual);
    }

    @Test
    public void testToOffsetDateTimeFromIsoStringInMap() {
        Converter converter = Mockito.mock(Converter.class);

        // 2. Map containing a single ISO‑8601 string value
        Map<String, Object> isoMap = new HashMap<>();
        String isoString = "2021-01-01T12:34:56+02:00";
        isoMap.put("value", isoString);   // the implementation looks for a "value" key

        OffsetDateTime expected = OffsetDateTime.parse(isoString);
        OffsetDateTime actual = MapConversions.toOffsetDateTime(isoMap, converter);

        assertEquals("Map with ISO‑8601 string should be parsed correctly", expected, actual);
    }

    @Test
    public void testToOffsetDateTimeNullInput() {
        Converter converter = Mockito.mock(Converter.class);
        assertNull("Null input should return null", MapConversions.toOffsetDateTime(null, converter));
    }
}
