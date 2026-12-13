package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toCalendar(Object, Converter)}.
 */
public class MapConversions_toCalendar_22_STest {

    @Test
    public void testToCalendar() {
        // -----------------------------------------------------------------
        // 1. When the source object is already a Calendar, the same instance
        //    should be returned (no conversion needed).
        // -----------------------------------------------------------------
        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(123_456_789L);
        Calendar fromCalendar = MapConversions.toCalendar(original, null);
        assertSame("When a Calendar is supplied, the same instance should be returned",
                original, fromCalendar);

        // -----------------------------------------------------------------
        // 2. When the source object is a java.util.Date, a new Calendar
        //    should be created with the same instant in time.
        // -----------------------------------------------------------------
        Date date = new Date(987_654_321L);
        Calendar fromDate = MapConversions.toCalendar(date, null);
        assertNotNull("Conversion from Date must not return null", fromDate);
        assertEquals("Calendar created from Date must have the same epoch millis",
                date.getTime(), fromDate.getTimeInMillis());

        // -----------------------------------------------------------------
        // 3. When a custom object is supplied, the provided Converter should be
        //    invoked.  We mock the Converter to return a pre‑constructed Calendar.
        // -----------------------------------------------------------------
        Object customObject = new Object();
        Calendar mockedCalendar = Calendar.getInstance();
        mockedCalendar.setTimeInMillis(55_555_555L);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, Calendar.class)).thenReturn(mockedCalendar);

        Calendar fromCustom = MapConversions.toCalendar(customObject, mockConverter);
        assertSame("The mocked Converter's result should be returned unchanged",
                mockedCalendar, fromCustom);
    }
}
