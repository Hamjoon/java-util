package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known instant
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        long expected = instant.toEpochMilli();

        // Act: call the method under test with the instant and a null converter (converter is not needed for Instant)
        long actual = LocalDateTimeConversions.toLong(instant, null);

        // Assert: the returned epoch‑millis matches the instant's epoch‑millis
        assertEquals("Epoch milliseconds should match the Instant's epoch milliseconds", expected, actual);
    }
}
