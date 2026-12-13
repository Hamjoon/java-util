package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toCalendar(Object, Converter)}.
 */
public class StringConversions_toCalendar_28_STest {

    @Test
    public void testToCalendar() {
        // Arrange – a mock Converter that should never be invoked for the
        // supported input types we are testing.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a java.util.Date to Calendar.
        Date now = new Date();
        Calendar fromDate = StringConversions.toCalendar(now, mockConverter);
        assertNotNull("Conversion from Date should not return null", fromDate);
        assertEquals("Calendar time must match the original Date",
                now.getTime(), fromDate.getTime().getTime());

        // Verify that the mock Converter was not used for the Date conversion.
        // In newer Mockito versions the method is called verifyNoInteractions.
        Mockito.verifyNoInteractions(mockConverter);

        // 2. Pass an existing Calendar – the same instance should be returned.
        Calendar original = Calendar.getInstance();
        original.setTime(now);
        Calendar fromCalendar = StringConversions.toCalendar(original, mockConverter);
        assertSame("When a Calendar is supplied, the same instance should be returned",
                original, fromCalendar);

        // 3. Null input should yield null output (no conversion attempted).
        assertNull("Null input must produce null output",
                StringConversions.toCalendar(null, mockConverter));
    }
}
