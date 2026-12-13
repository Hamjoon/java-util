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
        long epochMillis = cal.getTimeInMillis();

        // Mock a Converter – CalendarConversions does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Invoke the method under test
        Map<String, Object> result = CalendarConversions.toMap(cal, mockConverter);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must be a Map", result instanceof Map);
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);

        // Verify that each expected key is present and holds the correct value
        assertThat(result, Matchers.hasEntry("date", "2021-12-31"));
        assertThat(result, Matchers.hasEntry("time", "23:59:58.123"));
        assertThat(result, Matchers.hasEntry("zone", utc.getID()));
        assertThat(result, Matchers.hasEntry("epochMillis", epochMillis));
    }
}
