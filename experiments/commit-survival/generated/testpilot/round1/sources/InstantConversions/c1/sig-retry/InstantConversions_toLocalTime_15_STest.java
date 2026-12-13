package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.*;
import java.util.Collections;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link InstantConversions#toLocalTime(Object, Converter)}.
 */
public class InstantConversions_toLocalTime_15_STest {

    @Test
    public void testToLocalTime() {
        // create a mock Converter that safely returns an empty options map
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // 1. null input should return null (converter is not used)
        assertNull(InstantConversions.toLocalTime(null, mockConverter));

        // 2. Direct LocalTime should be returned unchanged
        LocalTime now = LocalTime.now();
        assertSame(now, InstantConversions.toLocalTime(now, mockConverter));

        // 3. LocalDateTime should be converted to its time component
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 20, 30, 123_456_789);
        LocalTime expectedFromLdt = ldt.toLocalTime();
        assertEquals(expectedFromLdt, InstantConversions.toLocalTime(ldt, mockConverter));

        // 4. String parsing – ISO‑8601 local time format
        String timeString = "12:34:56";
        LocalTime expectedFromString = LocalTime.of(12, 34, 56);
        assertEquals(expectedFromString, InstantConversions.toLocalTime(timeString, mockConverter));

        // 5. java.util.Date conversion – use UTC to make the test deterministic
        TimeZone originalTz = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            // 01:23:45 UTC on the epoch day
            long epochMillis = Duration.ofHours(1).plusMinutes(23).plusSeconds(45).toMillis();
            Date date = new Date(epochMillis);
            LocalTime expectedFromDate = LocalTime.of(1, 23, 45);
            assertEquals(expectedFromDate, InstantConversions.toLocalTime(date, mockConverter));
        } finally {
            TimeZone.setDefault(originalTz);
        }

        // 6. Fallback to Converter for an unsupported type
        Integer unsupported = 123;
        LocalTime fallback = LocalTime.MIDNIGHT;
        Mockito.when(mockConverter.convert(unsupported, LocalTime.class)).thenReturn(fallback);

        LocalTime result = InstantConversions.toLocalTime(unsupported, mockConverter);
        assertEquals(fallback, result);
        Mockito.verify(mockConverter).convert(unsupported, LocalTime.class);
    }
}
