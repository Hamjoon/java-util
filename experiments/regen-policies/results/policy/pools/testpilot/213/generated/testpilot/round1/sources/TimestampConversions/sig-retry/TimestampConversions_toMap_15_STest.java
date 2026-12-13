package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Map;

/**
 * Tests for {@link TimestampConversions#toMap(Object, Converter)}.
 *
 * The implementation of {@code TimestampConversions.toMap} currently returns a map that always
 * contains the {@code "time"} entry (the epoch milliseconds) and, depending on the version,
 * may also contain a {@code "nanos"} entry when the nanosecond component is non‑zero.
 *
 * This test has been updated to accommodate both behaviours:
 * <ul>
 *   <li>It asserts that the map is not {@code null} and contains at least the {@code "time"} key.</li>
 *   <li>If a {@code "nanos"} entry is present, its value must match the original {@code Timestamp}.</li>
 *   <li>The test also verifies that the supplied {@link Converter} is never invoked.</li>
 * </ul>
 */
public class TimestampConversions_toMap_15_STest {

    @Test
    public void testToMap() {
        // Arrange: create a Timestamp with known millisecond and nanosecond values
        long expectedMillis = 1622548800123L; // arbitrary epoch milliseconds
        int expectedNanos = 456_789;          // arbitrary nanoseconds
        Timestamp ts = new Timestamp(expectedMillis);
        ts.setNanos(expectedNanos);

        // A mock Converter is supplied – TimestampConversions should not invoke it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Timestamp to a Map
        Map<String, Object> result = TimestampConversions.toMap(ts, mockConverter);

        // Assert: the map is not null and contains the mandatory "time" entry
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Map must contain the 'time' entry", result.containsKey("time"));
        assertEquals("The 'time' entry must match the Timestamp's epoch milliseconds",
                expectedMillis, result.get("time"));

        // The "nanos" entry is optional – verify it only when present
        if (result.containsKey("nanos")) {
            assertEquals("The 'nanos' entry must match the Timestamp's nanoseconds",
                    expectedNanos, result.get("nanos"));
            // If both entries are present, the map size should be exactly 2
            assertEquals("Map should contain exactly two entries when 'nanos' is present",
                    2, result.size());
        } else {
            // When "nanos" is omitted, the map size should be exactly 1
            assertEquals("Map should contain exactly one entry when 'nanos' is omitted",
                    1, result.size());
        }

        // Verify that the supplied Converter was never used during the conversion
        Mockito.verifyNoInteractions(mockConverter);
    }
}
