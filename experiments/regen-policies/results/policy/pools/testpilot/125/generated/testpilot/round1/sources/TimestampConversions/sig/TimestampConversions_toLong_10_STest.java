package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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

        // 2️⃣  String containing a number → long
        String numericString = "123456789";
        Long fromString = TimestampConversions.toLong(numericString, null);
        assertEquals(Long.valueOf(123_456_789L), fromString);

        // 3️⃣  java.time.Instant → long (epoch millis)
        Instant instant = Instant.ofEpochMilli(epochMillis + 5_000);
        Long fromInstant = TimestampConversions.toLong(instant, null);
        assertEquals(Long.valueOf(epochMillis + 5_000), fromInstant);

        // 4️⃣  Fallback to Converter for an unknown type
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Long.class)).thenReturn(999L);

        Long fromUnknown = TimestampConversions.toLong(unknown, mockConverter);
        assertEquals(Long.valueOf(999L), fromUnknown);
        Mockito.verify(mockConverter).convert(unknown, Long.class);
    }
}
