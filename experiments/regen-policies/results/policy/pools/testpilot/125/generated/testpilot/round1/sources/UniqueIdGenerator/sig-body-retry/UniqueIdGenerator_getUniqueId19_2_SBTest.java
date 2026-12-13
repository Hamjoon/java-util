package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_SBTest {

    @Test
    public void testGetUniqueId19() throws Exception {
        // -----------------------------------------------------------------
        // Reset the internal static state so the test is deterministic.
        // -----------------------------------------------------------------
        setStaticField("lastGeneratedId19", 0L);
        setStaticField("lastTimeMillis19", 0L);
        setStaticField("count2", 0);

        // -----------------------------------------------------------------
        // Basic monotonicity: each call should return a larger value.
        // -----------------------------------------------------------------
        long first = UniqueIdGenerator.getUniqueId19();
        long second = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second ID should be greater than first ID", second > first);

        // -----------------------------------------------------------------
        // Simulate the situation where the per‑millisecond counter reaches
        // its limit (10 000). The implementation should wait for the next
        // millisecond, reset the counter and embed the new timestamp.
        // -----------------------------------------------------------------
        long now = System.currentTimeMillis();

        // Force the generator to think we are still in the same millisecond
        // and that the counter is one step away from overflow.
        setStaticField("lastTimeMillis19", now);
        setStaticField("count2", 9_999);
        setStaticField("lastGeneratedId19", 0L); // ensure no “lastGeneratedId” interference

        long overflowId = UniqueIdGenerator.getUniqueId19();

        // The high‑order part of the ID is the timestamp (milliseconds) multiplied by 1_000_000.
        long timestampPart = overflowId / 1_000_000L;
        // The timestamp may stay the same if the system clock hasn't ticked yet,
        // but it must never go backwards.
        assertTrue("Timestamp part should not go backwards after overflow",
                timestampPart >= now);

        // After the overflow handling the counter must be reset to 0.
        int countAfter = (int) getStaticField("count2");
        assertEquals("Counter should be reset after overflow", 0, countAfter);
    }

    // -----------------------------------------------------------------
    // Helper methods for reflective access to private static fields.
    // -----------------------------------------------------------------
    private static void setStaticField(String fieldName, Object value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        // The field may be of type int or long; handle both.
        if (f.getType() == int.class) {
            f.setInt(null, ((Number) value).intValue());
        } else {
            f.setLong(null, ((Number) value).longValue());
        }
    }

    private static Object getStaticField(String fieldName) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        if (f.getType() == int.class) {
            return f.getInt(null);
        }
        return f.getLong(null);
    }
}
