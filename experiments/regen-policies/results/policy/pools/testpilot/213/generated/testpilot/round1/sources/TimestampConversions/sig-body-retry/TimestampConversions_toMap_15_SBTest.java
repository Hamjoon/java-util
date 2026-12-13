package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Map;

public class TimestampConversions_toMap_15_SBTest {

    @Test
    public void testToMap() {
        // Use a fixed point in time for reproducible results
        Timestamp epoch = new Timestamp(0L); // 1970‑01‑01T00:00:00Z

        // Expected string representation produced by the same class
        String expected = TimestampConversions.toString(epoch, null);

        // Call the method under test
        Map<String, Object> result = TimestampConversions.toMap(epoch, null);

        // Verify the map contains exactly one entry with the correct key and value
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by TimestampConversions is defined in MapConversions.TIMESTAMP,
        // which is the literal string "timestamp". Using the literal keeps the test
        // independent of the constant's visibility.
        assertTrue("Map should contain the key 'timestamp'", result.containsKey("timestamp"));
        assertEquals("Value for key 'timestamp' should match the formatted string",
                     expected, result.get("timestamp"));
    }
}
