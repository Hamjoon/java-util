package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_20_STest {

    @Test
    public void testToTimestamp() {
        // Use an empty options map to avoid NPE inside MapConversions
        Map<String, Object> emptyOptions = Collections.emptyMap();

        // 1. null input should return null
        assertNull("null input must return null", MapConversions.toTimestamp(null, emptyOptions));

        // 2. Input already a Timestamp should be returned unchanged (same instance)
        Timestamp ts = new Timestamp(123456789L);
        assertSame("Timestamp input must be returned unchanged", ts,
                MapConversions.toTimestamp(ts, emptyOptions));

        // 3. java.util.Date should be converted to a Timestamp with the same epoch millis
        Date date = new Date(987654321L);
        Timestamp expectedFromDate = new Timestamp(date.getTime());
        assertEquals("Date should be converted to Timestamp with same epoch millis",
                expectedFromDate, MapConversions.toTimestamp(date, emptyOptions));

        // 4. Number (Long) should be interpreted as epoch millis
        Long epochMillis = 5_555_555L;
        Timestamp expectedFromNumber = new Timestamp(epochMillis);
        assertEquals("Number should be converted to Timestamp using its long value",
                expectedFromNumber, MapConversions.toTimestamp(epochMillis, emptyOptions));

        // 5. String in the standard SQL timestamp format should be parsed correctly
        String timestampString = "2023-01-01 12:34:56.789";
        Timestamp expectedFromString = Timestamp.valueOf(timestampString);
        assertEquals("String should be parsed into the correct Timestamp",
                expectedFromString, MapConversions.toTimestamp(timestampString, emptyOptions));
    }
}
