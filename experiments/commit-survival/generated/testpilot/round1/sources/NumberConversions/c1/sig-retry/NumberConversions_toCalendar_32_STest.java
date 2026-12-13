package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toCalendar(Object, Converter)}.
 */
public class NumberConversions_toCalendar_32_STest {

    @Test
    public void testToCalendar() {
        // 1. Null input should return null (regardless of converter)
        @SuppressWarnings("unchecked")
        Converter<Object, Calendar> nullSourceConverter = Mockito.mock(Converter.class);
        // The contract of NumberConversions is to return null when the source is null.
        // We therefore stub the mock to return null for a null source.
        Mockito.when(nullSourceConverter.convert(null, Calendar.class)).thenReturn(null);
        assertNull("Null source should produce null Calendar",
                NumberConversions.toCalendar(null, nullSourceConverter));

        // 2. Passing a Calendar should return the same instance
        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(987_654_321L);
        Calendar fromCalendar = NumberConversions.toCalendar(original, null);
        assertSame("When a Calendar is supplied it should be returned unchanged",
                original, fromCalendar);

        // 3. Converting a java.util.Date should produce a Calendar with the same instant
        Date date = new Date(123_456_789L);
        Calendar fromDate = NumberConversions.toCalendar(date, null);
        assertNotNull("Conversion from Date must not be null", fromDate);
        assertEquals("Calendar time should match Date time",
                date.getTime(), fromDate.getTimeInMillis());

        // 4. Converting a Long (epoch milliseconds) should produce a Calendar with the same instant
        Long epoch = 555_555_555L;
        Calendar fromLong = NumberConversions.toCalendar(epoch, null);
        assertNotNull("Conversion from Long must not be null", fromLong);
        assertEquals("Calendar time should match Long epoch millis",
                epoch.longValue(), fromLong.getTimeInMillis());

        // 5. When the source type is not directly supported, the supplied Converter should be used
        Object customSource = new Object();
        Calendar expected = Calendar.getInstance();
        expected.setTimeInMillis(111_111_111L);

        @SuppressWarnings("unchecked")
        Converter<Object, Calendar> mockConverter = Mockito.mock(Converter.class);
        // Assume the generic convert method signature: <T> T convert(Object from, Class<T> to);
        Mockito.when(mockConverter.convert(customSource, Calendar.class)).thenReturn(expected);

        Calendar fromCustom = NumberConversions.toCalendar(customSource, mockConverter);
        assertSame("Result should be the Calendar returned by the mock Converter",
                expected, fromCustom);
        Mockito.verify(mockConverter).convert(customSource, Calendar.class);
    }
}
