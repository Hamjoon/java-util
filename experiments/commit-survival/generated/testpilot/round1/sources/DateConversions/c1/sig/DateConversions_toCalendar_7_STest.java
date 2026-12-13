package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toCalendar(Object, Converter)}.
 */
public class DateConversions_toCalendar_7_STest {

    @Test
    public void testToCalendar() {
        // --------------------------------------------------------------------
        // 1) When the source object is a java.util.Date the method should
        //    create a Calendar with the same instant and must NOT invoke the
        //    supplied Converter.
        // --------------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        Date sourceDate = new Date(123_456_789L); // a deterministic epoch value

        Calendar resultFromDate = DateConversions.toCalendar(sourceDate, mockConverter);
        assertNotNull("Resulting Calendar should not be null", resultFromDate);
        assertEquals("Calendar time must match the source Date",
                sourceDate.getTime(), resultFromDate.getTimeInMillis());

        // No interaction with the converter is expected for a Date input.
        verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2) When the source object is not a type that DateConversions knows
        //    how to handle directly, it must delegate to the Converter.
        //    We simulate this by passing a String and configuring the mock to
        //    return a pre‑constructed Calendar.
        // --------------------------------------------------------------------
        Calendar expectedCalendar = Calendar.getInstance();
        expectedCalendar.setTimeInMillis(987_654_321L);

        // Configure the mock: when asked to convert the string to Calendar,
        // return the prepared instance.
        when(mockConverter.convert(eq("someString"), eq(Calendar.class)))
                .thenReturn(expectedCalendar);

        Calendar resultFromString = DateConversions.toCalendar("someString", mockConverter);
        assertSame("The Calendar returned should be the one supplied by the Converter",
                expectedCalendar, resultFromString);

        // Verify that the converter was called exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(eq("someString"), eq(Calendar.class));
    }
}
