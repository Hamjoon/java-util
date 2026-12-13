package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDate_7_STest {

    @Test
    public void testToLocalDate() {
        // Force a deterministic time‑zone for Date → LocalDate conversion
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // A mock Converter – the method under test does not need any real conversion
            Converter converter = Mockito.mock(Converter.class);

            // 1. Direct LocalDate – should be returned unchanged
            LocalDate direct = LocalDate.of(2022, 5, 10);
            assertSame("LocalDate should be returned unchanged",
                    direct,
                    LocalDateTimeConversions.toLocalDate(direct, converter));

            // 2. LocalDateTime – should be reduced to its date component
            LocalDateTime ldt = LocalDateTime.of(2022, 5, 10, 15, 30);
            assertEquals("LocalDateTime should be converted to its date part",
                    direct,
                    LocalDateTimeConversions.toLocalDate(ldt, converter));

            // 3. java.util.Date – epoch (0) should become 1970‑01‑01 in UTC
            Date epoch = new Date(0L);
            LocalDate epochDate = LocalDate.of(1970, 1, 1);
            assertEquals("Date epoch should map to 1970‑01‑01",
                    epochDate,
                    LocalDateTimeConversions.toLocalDate(epoch, converter));

            // 4. ISO‑8601 String – should be parsed as a LocalDate
            String iso = "2023-12-31";
            LocalDate parsed = LocalDate.of(2023, 12, 31);
            assertEquals("ISO‑8601 string should be parsed to LocalDate",
                    parsed,
                    LocalDateTimeConversions.toLocalDate(iso, converter));

            // 5. Map with year/month/day entries – should be assembled into a LocalDate
            CompactLinkedMap map = new CompactLinkedMap();
            map.put("year", 2021);
            map.put("month", 12);
            map.put("day", 25);
            LocalDate fromMap = LocalDate.of(2021, 12, 25);
            assertEquals("Map with year/month/day should be converted to LocalDate",
                    fromMap,
                    LocalDateTimeConversions.toLocalDate(map, converter));
        } finally {
            // Restore original time‑zone to avoid side effects on other tests
            TimeZone.setDefault(original);
        }
    }
}
