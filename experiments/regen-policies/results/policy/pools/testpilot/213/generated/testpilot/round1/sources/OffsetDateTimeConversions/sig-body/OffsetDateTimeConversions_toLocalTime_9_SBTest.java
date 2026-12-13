package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class OffsetDateTimeConversions_toLocalTime_9_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (not used for the supported types in this test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Convert from an OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 0,             // hour, minute, second, nano
                ZoneOffset.ofHours(-5));   // offset

        LocalTime expected = LocalTime.of(15, 30, 45);
        LocalTime actualFromOffsetDateTime = OffsetDateTimeConversions.toLocalTime(offsetDateTime, mockConverter);
        assertEquals("LocalTime derived from OffsetDateTime should match expected", expected, actualFromOffsetDateTime);

        // 2) Convert from an ISO‑8601 string representation
        String isoString = "2023-05-10T15:30:45-05:00";
        LocalTime actualFromString = OffsetDateTimeConversions.toLocalTime(isoString, mockConverter);
        assertEquals("LocalTime derived from ISO‑8601 string should match expected", expected, actualFromString);
    }
}
