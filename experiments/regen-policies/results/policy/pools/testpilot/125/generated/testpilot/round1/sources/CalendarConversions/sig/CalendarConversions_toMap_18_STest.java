package com.cedarsoftware.util.convert;

// com.cedarsoftware.util.convert.CalendarConversions
// static Map<String, Object> toMap(Object from, Converter converter)

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Map;
import java.util.TimeZone;

public class CalendarConversions_toMap_18_STest {

    @Test
    public void testToMap() {
        // Create a deterministic Calendar instance (UTC) with known field values
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar cal = new GregorianCalendar(utc);
        cal.set(Calendar.YEAR, 2021);
        cal.set(Calendar.MONTH, Calendar.DECEMBER); // 11 (0‑based)
        cal.set(Calendar.DAY_OF_MONTH, 31);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 58);
        cal.set(Calendar.MILLISECOND, 123);
        // Force calculation of the internal time value
        cal.getTimeInMillis();

        // Mock a Converter – CalendarConversions does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Invoke the method under test
        Map<String, Object> result = CalendarConversions.toMap(cal, mockConverter);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must be a Map", result instanceof Map);
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);

        // Verify that each expected key is present and holds the correct value
        assertThat(result, Matchers.hasEntry("year", cal.get(Calendar.YEAR)));
        assertThat(result, Matchers.hasEntry("month", cal.get(Calendar.MONTH)));
        assertThat(result, Matchers.hasEntry("day", cal.get(Calendar.DAY_OF_MONTH)));
        assertThat(result, Matchers.hasEntry("hour", cal.get(Calendar.HOUR_OF_DAY)));
        assertThat(result, Matchers.hasEntry("minute", cal.get(Calendar.MINUTE)));
        assertThat(result, Matchers.hasEntry("second", cal.get(Calendar.SECOND)));
        assertThat(result, Matchers.hasEntry("millisecond", cal.get(Calendar.MILLISECOND)));
        assertThat(result, Matchers.hasEntry("timezone", utc.getID()));
    }
}
