package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import static org.mockito.Mockito.*;

public class OffsetDateTimeConversions_toCalendar_8_STest {

    @Test
    public void testToCalendar() {
        // ----- 1. Direct OffsetDateTime instance -----
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,
                12, 30, 45,               // hour, minute, second
                123_000_000,               // nanosecond (123 ms)
                ZoneOffset.ofHoursMinutes(5, 30));

        Calendar cal = OffsetDateTimeConversions.toCalendar(odt, null);
        assertNotNull("Calendar should not be null for a direct OffsetDateTime", cal);
        assertEquals("Instant milliseconds must match",
                odt.toInstant().toEpochMilli(),
                cal.getTimeInMillis());
        assertEquals("TimeZone offset must reflect the OffsetDateTime offset",
                odt.getOffset().getTotalSeconds() * 1000,
                cal.getTimeZone().getRawOffset());

        // ----- 2. String input that requires a Converter -----
        String isoString = "2023-01-02T03:04:05+02:00";
        OffsetDateTime parsed = OffsetDateTime.parse(isoString);

        // Mock a Converter that knows how to turn the String into an OffsetDateTime
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(isoString, OffsetDateTime.class)).thenReturn(parsed);

        Calendar calFromString = OffsetDateTimeConversions.toCalendar(isoString, mockConverter);
        assertNotNull("Calendar should not be null when using a Converter", calFromString);
        assertEquals("Instant milliseconds must match after conversion via Converter",
                parsed.toInstant().toEpochMilli(),
                calFromString.getTimeInMillis());
        assertEquals("TimeZone offset must reflect the converted OffsetDateTime",
                parsed.getOffset().getTotalSeconds() * 1000,
                calFromString.getTimeZone().getRawOffset());
    }
}
