package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toInstant(Object, Converter)}.
 *
 * The original test passed a {@link java.util.Date} directly to {@code MapConversions.toInstant},
 * but the implementation expects a {@link java.util.Map} representation of an {@link java.time.Instant}
 * (or a {@link String} that can be handled by a {@link Converter}).  Supplying a {@code Date}
 * caused a {@code ClassCastException} because the method tried to treat the argument as a map.
 *
 * This fixed test supplies a proper map representation for a {@code Date} and also verifies
 * conversion via a mocked {@link Converter} for a {@code String}.
 */
public class MapConversions_toInstant_32_STest {

    @Test
    public void testToInstantFromMap() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a Map that represents an Instant.
        // -----------------------------------------------------------------
        // Use a Date to build the expected Instant and the map representation.
        Date date = new Date(1_609_459_200_000L); // 2020-12-31T00:00:00Z
        Instant expected = Instant.ofEpochMilli(date.getTime());

        // Map representation expected by MapConversions:
        //   "epochSecond" -> seconds since epoch
        //   "nano"        -> nanosecond adjustment
        CompactLinkedMap<String, Object> instantMap = new CompactLinkedMap<>();
        instantMap.put("epochSecond", expected.getEpochSecond());
        instantMap.put("nano", expected.getNano());

        Instant result = MapConversions.toInstant(instantMap, null);
        assertEquals("Instant derived from map should match the expected value", expected, result);
    }

    @Test
    public void testToInstantFromStringUsingConverter() {
        // -----------------------------------------------------------------
        // 2) Conversion from a String using a mocked Converter.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        String sourceString = "any-string-will-do";
        Instant expected = Instant.parse("2022-02-02T02:02:02Z");

        // The MapConversions implementation calls converter.convert(Object, Class)
        Mockito.when(mockConverter.convert(sourceString, Instant.class)).thenReturn(expected);

        Instant result = MapConversions.toInstant(sourceString, mockConverter);
        assertEquals("Instant derived via Converter should be the mocked value", expected, result);

        // Verify that the mock was actually invoked exactly once.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceString, Instant.class);
    }
}
