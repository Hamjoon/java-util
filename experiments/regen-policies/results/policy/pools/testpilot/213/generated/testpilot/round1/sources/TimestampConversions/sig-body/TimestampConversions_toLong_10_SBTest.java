package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;

public class TimestampConversions_toLong_10_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known Timestamp and a mock Converter (not used by the method)
        Timestamp ts = new Timestamp(123456789L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Timestamp to long
        long result = TimestampConversions.toLong(ts, mockConverter);

        // Assert: the returned value matches the Timestamp's epoch millis
        assertEquals(123456789L, result);

        // Additional check: passing a non‑Timestamp should cause a ClassCastException
        try {
            TimestampConversions.toLong("not a timestamp", mockConverter);
            fail("Expected ClassCastException when converting a non‑Timestamp object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
