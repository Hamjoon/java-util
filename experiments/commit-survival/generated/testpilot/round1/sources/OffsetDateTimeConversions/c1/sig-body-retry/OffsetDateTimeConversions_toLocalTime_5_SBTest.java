package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toLocalTime_5_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (the conversion logic for the tested types does not require it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Input is a ZonedDateTime – convert it to OffsetDateTime first,
        //    then verify that the extracted LocalTime matches the original ZonedDateTime's time.
        ZonedDateTime zonedDateTime = ZonedDateTime.of(2023, 5, 10, 8, 15, 30, 0, ZoneId.of("UTC"));
        OffsetDateTime offsetFromZoned = zonedDateTime.toOffsetDateTime(); // safe conversion
        LocalTime expectedFromZoned = zonedDateTime.toLocalTime();
        LocalTime actualFromZoned = OffsetDateTimeConversions.toLocalTime(offsetFromZoned, mockConverter);
        assertEquals("LocalTime extracted from ZonedDateTime (via OffsetDateTime) is incorrect",
                     expectedFromZoned, actualFromZoned);

        // 2) Input is an OffsetDateTime – should return its LocalTime unchanged
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 10, 22, 45, 0, 0, ZoneOffset.ofHours(-5));
        LocalTime expectedFromOffset = LocalTime.of(22, 45, 0);
        LocalTime actualFromOffset = OffsetDateTimeConversions.toLocalTime(offsetDateTime, mockConverter);
        assertEquals("LocalTime extracted from OffsetDateTime is incorrect",
                     expectedFromOffset, actualFromOffset);
    }
}
