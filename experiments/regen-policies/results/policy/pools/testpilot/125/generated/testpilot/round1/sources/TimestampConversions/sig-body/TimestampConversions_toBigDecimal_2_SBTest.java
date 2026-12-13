package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimestampConversions_toBigDecimal_2_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a Timestamp with a known instant (including nanos)
        Instant instant = Instant.parse("2023-01-01T12:34:56.789123456Z");
        Timestamp timestamp = Timestamp.from(instant);

        // The Converter is not used by InstantConversions#toBigDecimal in the current implementation,
        // so we can safely pass null.
        Converter converter = null;

        // Compute the expected result by delegating directly to InstantConversions
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);

        // Act: invoke the method under test
        BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, converter);

        // Assert: the two results must be equal
        assertEquals("TimestampConversions.toBigDecimal should delegate to InstantConversions correctly",
                expected, actual);
    }
}
