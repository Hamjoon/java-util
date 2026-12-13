package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Map;

import static org.junit.Assert.*;

public class TimestampConversions_toMap_8_STest {

    @Test
    public void testToMap() {
        // Create a known Timestamp (2021‑06‑01 00:00:00.123456789 UTC)
        Timestamp ts = new Timestamp(1622548800000L);
        ts.setNanos(123_456_789);

        // Provide a non‑null Converter instance (required by TimestampConversions.toMap)
        Converter converter = new Converter();

        // Convert the Timestamp to a Map using the method under test
        Map<String, Object> map = TimestampConversions.toMap(ts, converter);

        // Basic sanity checks
        assertNotNull("Resulting map must not be null", map);
        assertTrue("Resulting map should be a CompactLinkedMap",
                map instanceof CompactLinkedMap);

        // Verify the expected entries are present and correct
        assertEquals("The 'time' entry must match the Timestamp's epoch milliseconds",
                ts.getTime(), map.get("time"));
        assertEquals("The 'nanos' entry must match the Timestamp's nanos value",
                ts.getNanos(), map.get("nanos"));
    }
}
