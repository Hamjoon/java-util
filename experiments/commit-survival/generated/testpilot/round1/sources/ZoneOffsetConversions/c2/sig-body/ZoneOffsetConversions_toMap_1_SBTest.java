package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;

public class ZoneOffsetConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Converter is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter converter = Mockito.mock(Converter.class);

        // 1) Positive offset without seconds (seconds == 0) – SECONDS key must be omitted.
        ZoneOffset offsetNoSeconds = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0);
        Map<String, Object> mapNoSeconds = ZoneOffsetConversions.toMap(offsetNoSeconds, converter);
        assertEquals(2, mapNoSeconds.size());
        assertEquals(5, mapNoSeconds.get(ZoneOffsetConversions.HOURS));
        assertEquals(30, mapNoSeconds.get(ZoneOffsetConversions.MINUTES));
        assertFalse("SECONDS entry should be omitted when seconds == 0", mapNoSeconds.containsKey(ZoneOffsetConversions.SECONDS));

        // 2) Positive offset with non‑zero seconds – SECONDS key must be present.
        ZoneOffset offsetWithSeconds = ZoneOffset.ofHoursMinutesSeconds(3, 0, 15);
        Map<String, Object> mapWithSeconds = ZoneOffsetConversions.toMap(offsetWithSeconds, converter);
        assertEquals(3, mapWithSeconds.size());
        assertEquals(3, mapWithSeconds.get(ZoneOffsetConversions.HOURS));
        assertEquals(0, mapWithSeconds.get(ZoneOffsetConversions.MINUTES));
        assertEquals(15, mapWithSeconds.get(ZoneOffsetConversions.SECONDS));

        // 3) Zero offset (UTC) – both HOURS and MINUTES are zero, SECONDS omitted.
        ZoneOffset offsetZero = ZoneOffset.UTC;
        Map<String, Object> mapZero = ZoneOffsetConversions.toMap(offsetZero, converter);
        assertEquals(2, mapZero.size());
        assertEquals(0, mapZero.get(ZoneOffsetConversions.HOURS));
        assertEquals(0, mapZero.get(ZoneOffsetConversions.MINUTES));
        assertFalse("SECONDS entry should be omitted for UTC (seconds == 0)", mapZero.containsKey(ZoneOffsetConversions.SECONDS));
    }
}
