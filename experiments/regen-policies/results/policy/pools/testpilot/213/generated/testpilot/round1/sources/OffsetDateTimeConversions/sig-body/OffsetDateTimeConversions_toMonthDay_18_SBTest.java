package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.MonthDay;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OffsetDateTimeConversions_toMonthDay_18_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange – an OffsetDateTime at 23:00 UTC on 15‑Mar‑2023
        OffsetDateTime utcDateTime = OffsetDateTime.of(
                2023, 3, 15, 23, 0, 0, 0, ZoneOffset.UTC);

        // Mock the Converter and its Options
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);

        // 1️⃣  Zone that moves the instant to the next calendar day (UTC+02:00)
        when(options.getZoneId()).thenReturn(ZoneId.of("Europe/Helsinki"));
        MonthDay resultHelsinki = OffsetDateTimeConversions.toMonthDay(utcDateTime, converter);
        assertEquals("Date should roll over to the next day in Helsinki", MonthDay.of(3, 16), resultHelsinki);

        // 2️⃣  Zone that keeps the same calendar day (UTC)
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        MonthDay resultUtc = OffsetDateTimeConversions.toMonthDay(utcDateTime, converter);
        assertEquals("Date should stay the same in UTC", MonthDay.of(3, 15), resultUtc);

        // 3️⃣  Verify that a non‑OffsetDateTime argument throws ClassCastException
        try {
            OffsetDateTimeConversions.toMonthDay("not an OffsetDateTime", converter);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
