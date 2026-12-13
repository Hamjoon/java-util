package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Calendar;
import java.util.Date;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCalendar(Object, Converter)}.
 */
public class StringConversions_toCalendar_28_STest {

    @Test
    public void testToCalendar() {
        // --------------------------------------------------------------------
        // 1. Pass a Calendar – should be returned unchanged (same instance)
        // --------------------------------------------------------------------
        Calendar originalCal = Calendar.getInstance();
        originalCal.setTimeInMillis(1_600_000_000_000L); // fixed instant
        Calendar resultCal = StringConversions.toCalendar(originalCal, null);
        assertSame("When a Calendar is supplied it must be returned unchanged", originalCal, resultCal);

        // --------------------------------------------------------------------
        // 2. Pass a java.util.Date – should be converted to a Calendar with same time
        // --------------------------------------------------------------------
        Date date = new Date(1_600_000_123_456L);
        Calendar calFromDate = StringConversions.toCalendar(date, null);
        assertNotNull(calFromDate);
        assertEquals("Calendar created from Date must have identical time", date.getTime(),
                     calFromDate.getTimeInMillis());

        // --------------------------------------------------------------------
        // 3. Pass a Number (Long) – should be interpreted as epoch millis
        // --------------------------------------------------------------------
        Long epochMillis = 1_600_000_987_654L;
        Calendar calFromLong = StringConversions.toCalendar(epochMillis, null);
        assertNotNull(calFromLong);
        assertEquals("Calendar created from Long must have identical time", epochMillis.longValue(),
                     calFromLong.getTimeInMillis());

        // --------------------------------------------------------------------
        // 4. Pass a parsable date String – should be parsed and converted
        // --------------------------------------------------------------------
        // Using ISO‑8601 format which Instant.parse understands
        String isoDate = "2020-01-02T03:04:05Z";
        Calendar calFromString = StringConversions.toCalendar(isoDate, null);
        assertNotNull(calFromString);
        // Expected epoch millis for the given ISO‑8601 string
        long expectedMillis = Instant.parse(isoDate).toEpochMilli();
        assertEquals("Calendar created from ISO‑8601 String must match parsed Date",
                     expectedMillis, calFromString.getTimeInMillis());

        // --------------------------------------------------------------------
        // 5. Pass an unknown type – should delegate to the supplied Converter
        // --------------------------------------------------------------------
        Object unknown = new Object();
        Calendar delegatedCal = Calendar.getInstance();
        delegatedCal.setTimeInMillis(9_999_999L);

        // Mock a Converter that returns the delegatedCal for any unknown input
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Calendar.class)))
               .thenReturn(delegatedCal);

        Calendar calFromUnknown = StringConversions.toCalendar(unknown, mockConverter);
        assertNotNull(calFromUnknown);
        assertSame("When conversion is delegated, the Calendar returned by the Converter must be used",
                   delegatedCal, calFromUnknown);
        // Verify that the mock was indeed called once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(Calendar.class));
    }
}
