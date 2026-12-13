package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ZoneOffsetConversions#toMap(Object, Converter)}.
 */
public class ZoneOffsetConversions_toMap_1_SBTest {

    private static final String HOURS   = "hours";
    private static final String MINUTES = "minutes";
    private static final String SECONDS = "seconds";

    @Test
    public void testToMap() {
        // The Converter argument is not used by the implementation, but we must supply one.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Offset without seconds (seconds == 0) – the SECONDS entry must be omitted.
        ZoneOffset offsetNoSeconds = ZoneOffset.ofHoursMinutes(2, 30); // +02:30
        Map<String, Object> mapNoSeconds = ZoneOffsetConversions.toMap(offsetNoSeconds, mockConverter);

        // Verify the map type (CompactLinkedMap) – optional but useful.
        assertTrue("Result should be a CompactLinkedMap", mapNoSeconds instanceof CompactLinkedMap);

        // Verify hour and minute entries.
        assertEquals("Hours should be 2", 2, mapNoSeconds.get(HOURS));
        assertEquals("Minutes should be 30", 30, mapNoSeconds.get(MINUTES));

        // Seconds entry must be absent when it is zero.
        assertFalse("Seconds entry must be omitted when zero",
                mapNoSeconds.containsKey(SECONDS));

        // 2️⃣ Offset with non‑zero seconds – the SECONDS entry must be present.
        ZoneOffset offsetWithSeconds = ZoneOffset.ofHoursMinutesSeconds(5, 15, 20); // +05:15:20
        Map<String, Object> mapWithSeconds = ZoneOffsetConversions.toMap(offsetWithSeconds, mockConverter);

        // Verify hour, minute and second entries.
        assertEquals("Hours should be 5", 5, mapWithSeconds.get(HOURS));
        assertEquals("Minutes should be 15", 15, mapWithSeconds.get(MINUTES));
        assertEquals("Seconds should be 20", 20, mapWithSeconds.get(SECONDS));
    }
}
