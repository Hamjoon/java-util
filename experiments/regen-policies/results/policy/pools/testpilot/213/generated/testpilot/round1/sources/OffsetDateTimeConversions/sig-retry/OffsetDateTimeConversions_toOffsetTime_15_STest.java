package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toOffsetTime_15_STest {

    @Test
    public void testToOffsetTime() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should throw NullPointerException (the method does not accept null)
        try {
            OffsetDateTimeConversions.toOffsetTime(null, converter);
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // 2. Convert from OffsetDateTime – should produce the same OffsetTime
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,
                15, 30, 45, 0,
                ZoneOffset.ofHoursMinutes(2, 0));
        OffsetTime expectedFromOdt = offsetDateTime.toOffsetTime();
        OffsetTime actualFromOdt = OffsetDateTimeConversions.toOffsetTime(offsetDateTime, converter);
        assertEquals(expectedFromOdt, actualFromOdt);

        // 3. Convert from a correctly formatted String – should parse to the same OffsetTime
        String timeString = "15:30:45+02:00";
        OffsetTime actualFromString = OffsetDateTimeConversions.toOffsetTime(timeString, converter);
        assertEquals(expectedFromOdt, actualFromString);

        // 4. Pass‑through when the source is already an OffsetTime
        OffsetTime originalOffsetTime = OffsetTime.of(9, 15, 0, 0, ZoneOffset.ofHours(-5));
        OffsetTime actualFromOffsetTime = OffsetDateTimeConversions.toOffsetTime(originalOffsetTime, converter);
        assertEquals(originalOffsetTime, actualFromOffsetTime);
    }
}
