package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link StringConversions#toTimeZone(Object, Converter)}.
 */
public class StringConversions_toTimeZone_27_STest {

    @Test
    public void testToTimeZone() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should yield null
        assertNull("Null source must return null", StringConversions.toTimeZone(null, converter));

        // 2. A valid zone ID string should be converted to the corresponding TimeZone
        TimeZone la = StringConversions.toTimeZone("America/Los_Angeles", converter);
        assertNotNull("Conversion of a valid zone ID must not return null", la);
        assertEquals("America/Los_Angeles", la.getID());

        // 3. A Calendar carrying a TimeZone should yield that TimeZone
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("Europe/Paris"));
        TimeZone paris = StringConversions.toTimeZone(cal, converter);
        assertNotNull("Conversion of a Calendar must not return null", paris);
        assertEquals("Europe/Paris", paris.getID());

        // 4. A GMT offset string should be interpreted correctly
        TimeZone offset = StringConversions.toTimeZone("GMT+2", converter);
        // TimeZone normalises the ID to the form GMT+02:00
        assertNotNull("Conversion of a GMT offset must not return null", offset);
        assertEquals("GMT+02:00", offset.getID());
    }
}
