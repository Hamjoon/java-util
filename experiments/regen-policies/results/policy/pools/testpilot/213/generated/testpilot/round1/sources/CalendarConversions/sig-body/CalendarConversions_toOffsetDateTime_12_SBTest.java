package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class CalendarConversions_toOffsetDateTime_12_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: create a Calendar with a known instant and a fixed offset time zone
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+02:00"));
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.MARCH); // March = 2 (zero‑based)
        cal.set(Calendar.DAY_OF_MONTH, 15);
        cal.set(Calendar.HOUR_OF_DAY, 10);
        cal.set(Calendar.MINUTE, 30);
        cal.set(Calendar.SECOND, 45);
        cal.set(Calendar.MILLISECOND, 123);
        // Force computation of the internal time value
        cal.getTimeInMillis();

        // The method does not use the Converter, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(cal, mockConverter);

        // Build the expected OffsetDateTime using the same logic as the implementation
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(
                cal.getTimeZone().getOffset(cal.getTimeInMillis()) / 1000);
        OffsetDateTime expected = cal.toInstant().atOffset(expectedOffset);

        // Assert: the result matches the expected value and offset
        assertEquals("Converted OffsetDateTime does not match expected value", expected, result);
        assertEquals("Offset should be +02:00", expectedOffset, result.getOffset());
    }
}
