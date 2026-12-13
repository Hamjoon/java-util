package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDate_7_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter (the current implementation does not use it for the tested types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Input is a LocalDate – the implementation casts to LocalDateTime, so a ClassCastException is expected
        LocalDate ld = LocalDate.of(2023, Month.MAY, 15);
        try {
            LocalDateTimeConversions.toLocalDate(ld, mockConverter);
            fail("Expected ClassCastException when passing a LocalDate");
        } catch (ClassCastException e) {
            // expected
        }

        // 2. Input is a LocalDateTime – date part should be extracted
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 15, 10, 20, 30);
        assertEquals(ld, LocalDateTimeConversions.toLocalDate(ldt, mockConverter));

        // 3. Input is a ZonedDateTime – date part should be extracted (zone ignored)
        ZonedDateTime zdt = ZonedDateTime.of(ldt, ZoneId.of("America/New_York"));
        assertEquals(ld, LocalDateTimeConversions.toLocalDate(zdt, mockConverter));

        // 4. Input is an Instant – should be converted using the system default zone
        Instant instant = ldt.atZone(ZoneId.systemDefault()).toInstant();
        assertEquals(ld, LocalDateTimeConversions.toLocalDate(instant, mockConverter));

        // 5. Input is a java.util.Date – should be converted to the same calendar day
        Date date = Date.from(instant);
        assertEquals(ld, LocalDateTimeConversions.toLocalDate(date, mockConverter));

        // 6. Input is a java.sql.Timestamp – behaves like java.util.Date
        java.sql.Timestamp ts = java.sql.Timestamp.from(instant);
        assertEquals(ld, LocalDateTimeConversions.toLocalDate(ts, mockConverter));

        // 7. Input is a CompactMap containing a LocalDateTime under key "value"
        //    The conversion logic first checks for a Map and then extracts the value.
        CompactMap map = new CompactMap();
        map.put("value", ldt);
        assertEquals(ld, LocalDateTimeConversions.toLocalDate(map, mockConverter));

        // 8. Input is null – should return null (no exception)
        assertNull(LocalDateTimeConversions.toLocalDate(null, mockConverter));
    }
}
