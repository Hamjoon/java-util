package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;

import static org.junit.Assert.*;

public class TimestampConversions_toMap_12_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a known timestamp and a mocked Converter with a specific ZoneId
        long epochMillis = 1622548800123L; // 2021‑06‑01T12:00:00.123Z
        Timestamp timestamp = new Timestamp(epochMillis);
        // set nanos (the lower 9‑digit fraction of a second)
        timestamp.setNanos(123_456_789);

        ZoneId zoneId = ZoneId.of("America/New_York");

        // Mock the Options object that the Converter returns
        Options options = Mockito.mock(Options.class);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);

        // Mock the Converter itself
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act – invoke the method under test
        Map<String, Object> result = TimestampConversions.toMap(timestamp, converter);

        // Build the expected OffsetDateTime using the same zone the conversion logic uses
        OffsetDateTime expectedOdt = timestamp.toInstant()
                .atOffset(zoneId.getRules().getOffset(timestamp.toInstant()));

        // Assert – verify each entry in the map matches the expected values
        assertEquals(expectedOdt.toLocalDate().toString(),
                result.get(MapConversions.DATE));

        assertEquals(expectedOdt.toLocalTime().toString(),
                result.get(MapConversions.TIME));

        assertEquals(zoneId.toString(),
                result.get(MapConversions.ZONE));

        assertEquals(timestamp.getTime(),
                result.get(MapConversions.EPOCH_MILLIS));

        assertEquals(expectedOdt.getNano(),
                result.get(MapConversions.NANOS));
    }
}
