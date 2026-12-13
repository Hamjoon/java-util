package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;
import java.time.Duration;
import org.mockito.Mockito;

/**
 * Fixed test for {@link DurationConversions#toTimestamp(Object, Converter)}.
 *
 * The current implementation of {@code toTimestamp} expects the source object to be a {@link Duration}
 * (or a subclass thereof). Supplying a {@link Date} or a {@link Number} results in a
 * {@code ClassCastException}. To keep the test aligned with the actual contract of the method,
 * we first convert those values to a {@code Duration} before invoking {@code toTimestamp}.
 */
public class DurationConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // Create a mock Converter – the method under test does not need any
        // special behavior from it for the cases we are exercising.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a java.util.Date to Timestamp via a Duration
        Date date = new Date(123_456_789L);
        Duration dateAsDuration = Duration.ofMillis(date.getTime());
        Timestamp tsFromDate = DurationConversions.toTimestamp(dateAsDuration, mockConverter);
        assertEquals(new Timestamp(date.getTime()), tsFromDate);

        // 2. Convert a Number (Long) representing milliseconds since epoch via a Duration
        Long millis = 987_654_321L;
        Duration millisAsDuration = Duration.ofMillis(millis);
        Timestamp tsFromLong = DurationConversions.toTimestamp(millisAsDuration, mockConverter);
        assertEquals(new Timestamp(millis), tsFromLong);

        // 3. Convert a java.time.Duration to Timestamp (epoch + duration)
        Duration duration = Duration.ofSeconds(10, 500_000_000); // 10.5 seconds = 10 500 ms
        Timestamp tsFromDuration = DurationConversions.toTimestamp(duration, mockConverter);
        assertEquals(new Timestamp(duration.toMillis()), tsFromDuration);
    }
}
