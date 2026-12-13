package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // a mock Converter – the method under test does not need any conversion
        // for the types we are exercising, but the signature requires it.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Direct LocalTime instance – the current implementation throws a
        //    ClassCastException (it attempts to cast to LocalDateTime).  Verify that.
        LocalTime localTimeInput = LocalTime.of(13, 45, 30);
        try {
            LocalDateTimeConversions.toLocalTime(localTimeInput, converter);
            fail("Expected ClassCastException when passing a LocalTime directly");
        } catch (ClassCastException expected) {
            // expected behaviour
        }

        // 2. LocalDateTime – should be reduced to its LocalTime component.
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 9, 15, 5);
        assertEquals(ldt.toLocalTime(),
                LocalDateTimeConversions.toLocalTime(ldt, converter));

        // 3. java.sql.Time – should be converted via its toLocalTime() method.
        Time sqlTime = Time.valueOf(LocalTime.of(23, 59, 59));
        assertEquals(sqlTime.toLocalTime(),
                LocalDateTimeConversions.toLocalTime(sqlTime, converter));

        // 4. java.sql.Timestamp – should be converted via its toLocalDateTime().
        Timestamp ts = Timestamp.valueOf(LocalDateTime.of(2022, 12, 31, 0, 0, 1));
        assertEquals(ts.toLocalDateTime().toLocalTime(),
                LocalDateTimeConversions.toLocalTime(ts, converter));

        // 5. OffsetTime – should lose the offset and keep the LocalTime.
        OffsetTime offsetTime = OffsetTime.of(12, 30, 0, 0, java.time.ZoneOffset.ofHours(-5));
        assertEquals(offsetTime.toLocalTime(),
                LocalDateTimeConversions.toLocalTime(offsetTime, converter));

        // 6. Null input – should safely return null.
        assertNull(LocalDateTimeConversions.toLocalTime(null, converter));
    }
}
