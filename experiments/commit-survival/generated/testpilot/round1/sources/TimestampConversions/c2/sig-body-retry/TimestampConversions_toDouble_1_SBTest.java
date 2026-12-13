package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toDouble(Object, Converter)}.
 */
public class TimestampConversions_toDouble_1_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: an Instant representing 10 seconds and 250,000,000 nanoseconds (i.e. 10.25 seconds)
        Instant instant = Instant.ofEpochSecond(10, 250_000_000L);
        // Convert the Instant to a java.sql.Timestamp, which is what TimestampConversions expects
        Timestamp timestamp = Timestamp.from(instant);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Timestamp to a double number of seconds
        double result = TimestampConversions.toDouble(timestamp, mockConverter);

        // Assert: the result should be exactly 10.25 (within a tiny epsilon)
        assertEquals("The double conversion of the Timestamp should equal 10.25 seconds",
                     10.25, result, 1e-12);
    }
}
