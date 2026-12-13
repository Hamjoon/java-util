package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;

public class TimestampConversions_toLong_10_STest {

    @Test
    public void testToLong() {
        // 1️⃣  java.sql.Timestamp → long (epoch millis)
        long epochMillis = 1_620_000_000_000L;
        Timestamp ts = new Timestamp(epochMillis);
        Long fromTimestamp = TimestampConversions.toLong(ts, null);
        assertEquals(Long.valueOf(epochMillis), fromTimestamp);

        // 2️⃣  String containing a number → long (via Converter)
        String numericString = "123456789";
        Converter mockConverter = Mockito.mock(Converter.class);
        // mock conversion for the numeric string
        Mockito.when(mockConverter.convert(numericString, Long.class)).thenReturn(123_456_789L);
        // mock conversion for an unknown type (used later)
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Long.class)).thenReturn(999L);

        Long fromString = TimestampConversions.toLong(numericString, mockConverter);
        assertEquals(Long.valueOf(123_456_789L), fromString);
        Mockito.verify(mockConverter).convert(numericString, Long.class);

        // 3️⃣  java.time.Instant → long (epoch millis)
        Instant instant = Instant.ofEpochMilli(epochMillis + 5_000);
        Long fromInstant = TimestampConversions.toLong(instant, null);
        assertEquals(Long.valueOf(epochMillis + 5_000), fromInstant);

        // 4️⃣  Fallback to Converter for an unknown type
        Long fromUnknown = TimestampConversions.toLong(unknown, mockConverter);
        assertEquals(Long.valueOf(999L), fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, Long.class);
    }
}
