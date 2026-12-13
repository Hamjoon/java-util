package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toLocalTime(Object, Converter)}.
 */
public class StringConversions_toLocalTime_31_SBTest {

    @Test
    public void testToLocalTime() {
        // a mock Converter – the implementation of toLocalTime does not depend on it directly,
        // it is only passed through to the internal toZonedDateTime call.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct LocalTime parsing succeeds.
        LocalTime direct = StringConversions.toLocalTime("13:45:30", mockConverter);
        assertEquals(LocalTime.of(13, 45, 30), direct);

        // 2. Direct parsing fails, but the string is a valid ZonedDateTime.
        //    The method should fall back to ZonedDateTime parsing and return the local time part.
        String zonedStr = "2021-08-19T13:45:30+02:00[Europe/Paris]";
        LocalTime fromZoned = StringConversions.toLocalTime(zonedStr, mockConverter);
        assertEquals(LocalTime.of(13, 45, 30), fromZoned);

        // 3. Neither LocalTime nor ZonedDateTime parsing works – method must return null.
        LocalTime invalid = StringConversions.toLocalTime("not a time", mockConverter);
        assertNull(invalid);
    }
}
