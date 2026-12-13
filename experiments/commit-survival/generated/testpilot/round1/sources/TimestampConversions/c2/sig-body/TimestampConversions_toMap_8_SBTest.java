package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class TimestampConversions_toMap_8_SBTest {

    /**
     * Verifies that {@link TimestampConversions#toMap(Object, Converter)} creates a map with the
     * expected keys and values when a {@link Date} is supplied. The test uses a mocked {@link Converter}
     * that returns a simple options object exposing a {@code ZoneId}. The expected map entries are
     * derived from the same conversion logic that the method under test uses.
     */
    @Test
    public void testToMap() {
        // ------------------------------------------------------------
        // Arrange – a known instant and a converter that reports UTC
        // ------------------------------------------------------------
        long epochMillis = 1_622_548_800_123L;               // 2021‑06‑01T12:00:00.123Z
        Date date = new Date(epochMillis);

        // Simple options holder exposing a ZoneId – this matches the contract used by TimestampConversions
        class SimpleOptions {
            private final ZoneId zoneId;
            SimpleOptions(ZoneId zoneId) { this.zoneId = zoneId; }
            public ZoneId getZoneId() { return zoneId; }
        }

        // Mock the Converter to return our SimpleOptions when getOptions() is called
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(new SimpleOptions(ZoneId.of("UTC")));

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        Map<String, Object> result = TimestampConversions.toMap(date, converter);

        // ------------------------------------------------------------
        // Assert – verify the map contains the correct entries
        // ------------------------------------------------------------
        // Compute the expected OffsetDateTime using the same helper (ensures consistency)
        OffsetDateTime expectedOdt = TimestampConversions.toOffsetDateTime(date, converter);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly five entries", 5, result.size());

        assertEquals("DATE entry mismatch",
                expectedOdt.toLocalDate().toString(),
                result.get(MapConversions.DATE));

        assertEquals("TIME entry mismatch",
                expectedOdt.toLocalTime().toString(),
                result.get(MapConversions.TIME));

        assertEquals("ZONE entry mismatch",
                ZoneId.of("UTC").toString(),
                result.get(MapConversions.ZONE));

        assertEquals("EPOCH_MILLIS entry mismatch",
                epochMillis,
                result.get(MapConversions.EPOCH_MILLIS));

        assertEquals("NANOS entry mismatch",
                expectedOdt.getNano(),
                result.get(MapConversions.NANOS));
    }
}
