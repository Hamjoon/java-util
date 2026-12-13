package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_20_SDTest {

    @Test
    public void testToTimestamp() {
        // Mock Converter – MapConversions uses it to coerce map values to the required types.
        // We configure the mock to simply return the supplied value (identity conversion)
        // so that no NullPointerException is thrown.
        Converter converter = Mockito.mock(Converter.class, invocation -> invocation.getArgument(0));

        // --------------------------------------------------------------------
        // Scenario 1: Map with individual date‑time fields plus explicit nanos
        // --------------------------------------------------------------------
        CompactLinkedMap mapWithFields = new CompactLinkedMap();
        mapWithFields.put("year",   2023);
        mapWithFields.put("month",  5);   // May (1‑based as used by MapConversions)
        mapWithFields.put("day",    15);
        mapWithFields.put("hour",   12);
        mapWithFields.put("minute", 30);
        mapWithFields.put("second", 45);
        mapWithFields.put("millis", 123);
        mapWithFields.put("nanos",  456_789); // additional nanoseconds beyond millis

        Timestamp tsFromFields = MapConversions.toTimestamp(mapWithFields, converter);

        // Expected timestamp built from the same components (millis + nanos = 123 456 789 ns)
        Timestamp expected = Timestamp.valueOf("2023-05-15 12:30:45.123456789");

        assertEquals("Timestamp milliseconds should match", expected.getTime(), tsFromFields.getTime());
        assertEquals("Timestamp nanos should match", expected.getNanos(), tsFromFields.getNanos());

        // --------------------------------------------------------------------
        // Scenario 2: Map with a full timestamp string and a separate nanos entry
        // The string already contains sub‑millisecond resolution, so the extra
        // "nanos" entry must be ignored according to the Javadoc comment.
        // --------------------------------------------------------------------
        CompactLinkedMap mapWithString = new CompactLinkedMap();
        mapWithString.put("time",   "2023-05-15 12:30:45.123456789");
        mapWithString.put("nanos",  999); // should be ignored

        Timestamp tsFromString = MapConversions.toTimestamp(mapWithString, converter);

        assertEquals("Timestamp milliseconds should match when using string", expected.getTime(), tsFromString.getTime());
        assertEquals("Timestamp nanos should match when using string (nanos entry ignored)", expected.getNanos(), tsFromString.getNanos());

        // No further verification is required – the mock is configured to safely handle all calls.
    }
}
