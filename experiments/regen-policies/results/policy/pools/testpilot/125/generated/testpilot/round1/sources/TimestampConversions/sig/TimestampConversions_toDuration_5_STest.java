package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;

import static org.junit.Assert.*;

public class TimestampConversions_toDuration_5_STest {

    @Test
    public void testToDuration() {
        // 1. Direct Duration instance – should be returned unchanged (equal)
        Duration direct = Duration.ofSeconds(10);
        assertEquals(direct, TimestampConversions.toDuration(direct, null));

        // 2. java.sql.Timestamp – converted to Duration based on epoch milliseconds
        Timestamp ts = new Timestamp(12345L);
        Duration expectedFromTimestamp = Duration.ofMillis(ts.getTime());
        assertEquals(expectedFromTimestamp, TimestampConversions.toDuration(ts, null));

        // 3. ISO‑8601 string – parsed by Duration.parse(...)
        String isoString = "PT2H30M";
        Duration expectedFromString = Duration.ofHours(2).plusMinutes(30);
        assertEquals(expectedFromString, TimestampConversions.toDuration(isoString, null));

        // 4. Number (Long) interpreted as milliseconds
        Long millis = 5_000L;
        Duration expectedFromNumber = Duration.ofMillis(millis);
        assertEquals(expectedFromNumber, TimestampConversions.toDuration(millis, null));

        // 5. Delegation to a custom Converter for an otherwise unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        String customObject = "custom";
        Duration customDuration = Duration.ofDays(1);
        Mockito.when(mockConverter.convert(customObject, Duration.class)).thenReturn(customDuration);

        assertEquals(customDuration, TimestampConversions.toDuration(customObject, mockConverter));
    }
}
