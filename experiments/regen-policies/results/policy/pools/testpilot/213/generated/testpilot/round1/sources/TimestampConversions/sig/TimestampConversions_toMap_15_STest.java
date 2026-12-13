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

        // Assert: the map contains the expected entries and no extra data
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("The 'time' entry must match the Timestamp's epoch milliseconds",
                expectedMillis, result.get("time"));
        assertEquals("The 'nanos' entry must match the Timestamp's nanoseconds",
                expectedNanos, result.get("nanos"));

        // Verify that the supplied Converter was never used during the conversion
        Mockito.verifyNoInteractions(mockConverter);
    }
}
