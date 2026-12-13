package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.sql.Timestamp;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_20_SDTest {

    @Test
    public void testToTimestamp() {
        // ------------------------------------------------------------
        // 1) Time string already contains nanosecond resolution.
        //    The "nanos" entry in the map must be ignored – the value
        //    from the string takes precedence.
        // ------------------------------------------------------------
        CompactLinkedMap mapWithFullNanos = new CompactLinkedMap();
        mapWithFullNanos.put("time", "2023-03-15 12:34:56.123456789");
        // a conflicting nanos entry – should be ignored
        mapWithFullNanos.put("nanos", 987_654_321);

        // Use a real Converter instance instead of a mock – the real
        // implementation knows how to handle the values we provide.
        Converter realConverter = new Converter();
        Timestamp tsFromFullNanos = MapConversions.toTimestamp(mapWithFullNanos, realConverter);

        Timestamp expectedFullNanos = Timestamp.valueOf("2023-03-15 12:34:56.123456789");
        assertEquals("Timestamp created from full‑nanosecond string should match expected value",
                expectedFullNanos, tsFromFullNanos);
        assertEquals("Nanos field must reflect the string, not the map entry",
                expectedFullNanos.getNanos(), tsFromFullNanos.getNanos());

        // ------------------------------------------------------------
        // 2) Time string contains only millisecond resolution, but a
        //    separate "nanos" entry is supplied.  The nanos entry should
        //    be merged into the final Timestamp.
        // ------------------------------------------------------------
        CompactLinkedMap mapWithMillisAndNanos = new CompactLinkedMap();
        mapWithMillisAndNanos.put("time", "2023-03-15 12:34:56.123"); // milliseconds only
        mapWithMillisAndNanos.put("nanos", 456_789);               // additional nanoseconds

        Timestamp tsFromMillisAndNanos = MapConversions.toTimestamp(mapWithMillisAndNanos, realConverter);

        // The expected nanosecond value is 123 000 000 (from the string) + 456 789 = 123 456 789
        Timestamp expectedMillisAndNanos = Timestamp.valueOf("2023-03-15 12:34:56.123456789");
        assertEquals("Timestamp should combine millisecond string with nanos map entry",
                expectedMillisAndNanos, tsFromMillisAndNanos);
        assertEquals("Combined nanos must be correct",
                expectedMillisAndNanos.getNanos(), tsFromMillisAndNanos.getNanos());
    }
}
