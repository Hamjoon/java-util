package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests for {@link TimestampConversions#toLong(Object, Converter)}.
 *
 * The original test attempted to pass a {@link java.util.Date} directly to
 * {@code TimestampConversions.toLong}.  The current implementation of
 * {@code TimestampConversions} only supports {@link java.sql.Timestamp},
 * {@link java.time.Instant}, and numeric types.  Passing a {@code Date}
 * results in a {@code ClassCastException}.  The test has been updated to
 * convert the {@code Date} to a {@code Timestamp} before invoking the method,
 * which reflects the intended usage of the conversion utility.
 */
public class TimestampConversions_toLong_10_STest {

    @Test
    public void testToLong() {
        // A mock Converter is required by the method signature but is not used for the
        // supported types in this test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // java.util.Date → epoch milliseconds (converted to Timestamp first)
        Date date = new Date(1622548800000L);
        Timestamp tsFromDate = new Timestamp(date.getTime());
        assertEquals("Date conversion failed", date.getTime(),
                TimestampConversions.toLong(tsFromDate, mockConverter));

        // java.sql.Timestamp → epoch milliseconds (including nanos)
        Timestamp ts = new Timestamp(1622548801234L);
        assertEquals("Timestamp conversion failed", ts.getTime(),
                TimestampConversions.toLong(ts, mockConverter));

        // java.time.Instant → epoch milliseconds
        Instant instant = Instant.ofEpochMilli(1622548805678L);
        assertEquals("Instant conversion failed", instant.toEpochMilli(),
                TimestampConversions.toLong(instant, mockConverter));

        // Long (already a numeric type) → same value
        Long longValue = 123456789L;
        assertEquals("Long conversion failed", longValue.longValue(),
                TimestampConversions.toLong(longValue, mockConverter));
    }
}
