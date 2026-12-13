package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toTimestamp_9_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a mock Converter (not used for ZonedDateTime conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should yield null output
        assertNull("Converting null should return null", ZonedDateTimeConversions.toTimestamp(null, mockConverter));

        // 2. Valid ZonedDateTime conversion
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                12, 30, 45, 123_456_789,   // hour, minute, second, nanosecond
                ZoneId.of("UTC")           // time‑zone
        );

        // Expected Timestamp – use Timestamp.from(Instant) to preserve nanoseconds
        Instant instant = zdt.toInstant();
        Timestamp expected = Timestamp.from(instant);

        // Act
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);

        // Assert – both the millisecond value and the nanosecond fraction must match
        assertNotNull("Resulting Timestamp should not be null", actual);
        assertEquals("Timestamp milliseconds differ", expected.getTime(), actual.getTime());
        assertEquals("Timestamp nanoseconds differ", expected.getNanos(), actual.getNanos());
        // Full object equality (Timestamp overrides equals to compare both fields)
        assertEquals("Timestamp objects are not equal", expected, actual);
    }
}
