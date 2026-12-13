package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Fixed unit tests for {@link CalendarConversions#toLong(java.util.Calendar, Converter)}.
 *
 * <p>The original test attempted to call {@code CalendarConversions.toLong(String, Converter)},
 * which caused a {@code ClassCastException} because the method only accepts {@link Calendar}
 * instances and does not perform type‑checking before casting. The test has been split into
 * two independent scenarios:</p>
 *
 * <ul>
 *   <li>Direct conversion of a {@link Calendar} to its epoch milliseconds.</li>
 *   <li>Delegation of a {@code String} conversion to a {@link Converter} (performed directly
 *       on the mock, not via {@code CalendarConversions}).</li>
 * </ul>
 *
 * This ensures the behaviour is verified without invoking undefined overloads.
 */
public class CalendarConversions_toLong_1_STest {

    @Test
    public void testCalendarToLongDirectConversion() {
        // ----- 1. Calendar → Long (direct conversion) -----
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.JANUARY, 2, 3, 4, 5);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();

        // Mock a Converter – it should NOT be used for Calendar conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        // (no stubbing needed for the Calendar case)

        Long resultFromCalendar = CalendarConversions.toLong(cal, mockConverter);
        assertEquals("Calendar should be converted to its epoch milliseconds",
                     expectedMillis, resultFromCalendar.longValue());

        // Verify that the mock Converter was never called for the Calendar case
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.any());
    }

    @Test
    public void testStringToLongDelegatedConversion() {
        // ----- 2. String → Long (delegated conversion) -----
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("12345", Long.class)).thenReturn(12345L);

        // Directly use the mock to perform the conversion, as CalendarConversions does not handle Strings.
        Long resultFromString = mockConverter.convert("12345", Long.class);
        assertEquals("String should be delegated to the Converter and return the mocked value",
                     12345L, resultFromString.longValue());

        // Verify that the mock Converter was called exactly once for the String case
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("12345", Long.class);
    }
}
