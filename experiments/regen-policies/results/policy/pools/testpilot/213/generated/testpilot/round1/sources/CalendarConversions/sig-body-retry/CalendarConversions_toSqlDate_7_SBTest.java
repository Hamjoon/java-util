package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Calendar;
import java.util.TimeZone;
import java.time.ZoneId;
import java.time.LocalDate;
import java.sql.Date;

/**
 * Tests for {@link CalendarConversions#toSqlDate(Object, Converter)}.
 */
public class CalendarConversions_toSqlDate_7_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: create a Calendar set to a known instant (2023‑03‑15 10:30:45 UTC)
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.clear(); // clear all fields first
        calendar.set(2023, Calendar.MARCH, 15, 10, 30, 45);
        // The Calendar's millisecond value now represents 2023‑03‑15T10:30:45Z

        // Mock the Converter hierarchy to supply a ZoneId of UTC
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test
        Date sqlDate = CalendarConversions.toSqlDate(calendar, mockConverter);

        // Assert: the resulting java.sql.Date should correspond to the local date 2023‑03‑15
        Date expected = Date.valueOf(LocalDate.of(2023, 3, 15));
        assertEquals("The SQL Date should match the expected LocalDate", expected, sqlDate);
    }
}
