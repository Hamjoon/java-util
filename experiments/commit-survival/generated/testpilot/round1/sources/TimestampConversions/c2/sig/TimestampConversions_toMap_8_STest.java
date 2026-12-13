package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.sql.Timestamp;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class TimestampConversions_toMap_8_STest {

    @Test
    public void testToMap() {
        // Create a Timestamp with a known value (including nanoseconds)
        Timestamp ts = Timestamp.valueOf("2023-05-15 12:34:56.123456789");

        // Call the method under test – the Converter argument is not used for Timestamp,
        // so we can safely pass null.
        Map<String, Object> result = TimestampConversions.toMap(ts, null);

        // Verify that the returned map is the expected implementation
        assertThat(result, instanceOf(CompactLinkedMap.class));

        // Verify that all expected keys are present and have the correct values
        assertEquals(2023, result.get("year"));
        assertEquals(5,    result.get("month"));   // months are 1‑based (May = 5)
        assertEquals(15,   result.get("day"));
        assertEquals(12,   result.get("hour"));
        assertEquals(34,   result.get("minute"));
        assertEquals(56,   result.get("second"));
        assertEquals(123456789, result.get("nano"));

        // No extra keys should be present
        assertEquals(7, result.size());
    }
}
