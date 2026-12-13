package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link TimestampConversions#toDate(Object, Converter)}.
 */
public class TimestampConversions_toDate_8_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a known timestamp with both millisecond and nanosecond components
        long epochMilli = 1_640_995_200_123L; // 2022-01-01T00:00:00.123Z
        Timestamp ts = new Timestamp(epochMilli);
        ts.setNanos(123_456_789); // adds 0.456789 ms to the instant

        // Act: invoke the method under test
        Date result = TimestampConversions.toDate(ts, null);

        // Assert: the result should be exactly the Date derived from the Timestamp's Instant
        Instant expectedInstant = ts.toInstant(); // Timestamp's own conversion logic
        Date expectedDate = Date.from(expectedInstant);
        assertEquals("Converted Date does not match expected value", expectedDate, result);
    }
}
