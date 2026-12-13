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
import static org.mockito.Mockito.when;

public class ZonedDateTimeConversions_toTimestamp_9_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a mock Converter (used by ZonedDateTimeConversions)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should yield null output
        assertNull("Converting null should return null",
                ZonedDateTimeConversions.toTimestamp(null, mockConverter));

        // 2. Valid ZonedDateTime conversion
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                12, 30, 45, 123_456_789,   // hour, minute, second, nanosecond
                ZoneId.of("UTC")           // time‑zone
        );

        // Stub the mock so that it returns the supplied ZonedDateTime when asked to convert
        when(mockConverter.convert(zdt, ZonedDateTime.class)).thenReturn(zdt);
        // Also stub the conversion for a null source (the method will call convert(null, …) internally)
        when(mockConverter.convert(null, ZonedDateTime.class)).thenReturn(null);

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
