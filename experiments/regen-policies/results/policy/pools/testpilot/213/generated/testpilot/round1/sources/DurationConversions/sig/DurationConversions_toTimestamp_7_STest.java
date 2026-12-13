package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.util.Date;
import java.time.Duration;
import org.mockito.Mockito;

public class DurationConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // Create a mock Converter – the method under test does not need any
        // special behavior from it for the cases we are exercising.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a java.util.Date to Timestamp
        Date date = new Date(123_456_789L);
        Timestamp tsFromDate = DurationConversions.toTimestamp(date, mockConverter);
        assertEquals(new Timestamp(date.getTime()), tsFromDate);

        // 2. Convert a Number (Long) representing milliseconds since epoch
        Long millis = 987_654_321L;
        Timestamp tsFromLong = DurationConversions.toTimestamp(millis, mockConverter);
        assertEquals(new Timestamp(millis), tsFromLong);

        // 3. Convert a java.time.Duration to Timestamp (epoch + duration)
        Duration duration = Duration.ofSeconds(10, 500_000_000); // 10.5 seconds = 10 500 ms
        Timestamp tsFromDuration = DurationConversions.toTimestamp(duration, mockConverter);
        assertEquals(new Timestamp(duration.toMillis()), tsFromDuration);
    }
}
