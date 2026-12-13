package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.CompactMap;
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
        // Arrange: a known timestamp (including nanoseconds)
        long epochMilli = 1_600_000_000_000L; // 2020-09-13T12:26:40Z
        int nanos = 123_456_789; // extra nanoseconds beyond the millisecond precision
        Timestamp ts = new Timestamp(epochMilli);
        ts.setNanos(nanos); // Timestamp stores nanoseconds; toInstant will include them

        // Mock a Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Timestamp to a Date
        Date result = TimestampConversions.toDate(ts, mockConverter);

        // Assert: the Date should represent the same instant as the original Timestamp
        Instant expectedInstant = ts.toInstant();
        Date expectedDate = Date.from(expectedInstant);
        assertEquals("Converted Date does not match expected instant", expectedDate, result);
        assertEquals("Millisecond value should be equal", expectedDate.getTime(), result.getTime());

        // Additional check: passing a non‑Timestamp should result in a ClassCastException
        Object notATimestamp = new Object();
        try {
            TimestampConversions.toDate(notATimestamp, mockConverter);
            fail("Expected ClassCastException when passing a non‑Timestamp object");
        } catch (ClassCastException e) {
            // Expected path – optionally verify the message contains the class name
            assertThat(e.getMessage(), Matchers.containsString("java.sql.Timestamp"));
        }
    }
}
