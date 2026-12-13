package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toOffsetDateTime_2_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1️⃣  OffsetDateTime input – should be returned unchanged
        OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        assertSame("When the source is already an OffsetDateTime it must be returned as‑is",
                odt, LocalDateTimeConversions.toOffsetDateTime(odt, null));

        // 2️⃣  LocalDateTime input – should be converted to UTC OffsetDateTime
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 10, 15, 30, 45);
        OffsetDateTime expectedFromLdt = ldt.atOffset(ZoneOffset.UTC);
        assertEquals("LocalDateTime must be converted to an OffsetDateTime with UTC offset",
                expectedFromLdt, LocalDateTimeConversions.toOffsetDateTime(ldt, null));

        // 3️⃣  java.util.Date input – must become an OffsetDateTime at UTC
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        Date date = Date.from(instant);
        OffsetDateTime expectedFromDate = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
        assertEquals("Date must be converted to an OffsetDateTime at UTC",
                expectedFromDate, LocalDateTimeConversions.toOffsetDateTime(date, null));

        // 4️⃣  String input – conversion delegated to the supplied Converter
        String str = "2024-02-29T10:20:30";
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDateTime parsed = LocalDateTime.of(2024, 2, 29, 10, 20, 30);
        Mockito.when(mockConverter.convert(str, LocalDateTime.class)).thenReturn(parsed);

        OffsetDateTime expectedFromString = parsed.atOffset(ZoneOffset.UTC);
        OffsetDateTime actualFromString = LocalDateTimeConversions.toOffsetDateTime(str, mockConverter);

        assertEquals("String should be converted via the provided Converter to an OffsetDateTime",
                expectedFromString, actualFromString);
        Mockito.verify(mockConverter).convert(str, LocalDateTime.class);
    }
}
