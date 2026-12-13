package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // a mock Converter – the method under test should not need to call it for the
        // types we are exercising, but we provide a harmless stub just in case.
        Converter converter = Mockito.mock(Converter.class);
        // No stubbing is required because LocalDateTimeConversions.toLocalTime does not
        // invoke any methods on the Converter for the inputs we are testing.

        // 1. null input → null result
        assertNull(LocalDateTimeConversions.toLocalTime(null, converter));

        // 2. LocalTime → same instance
        LocalTime lt = LocalTime.of(13, 45, 30);
        assertSame(lt, LocalDateTimeConversions.toLocalTime(lt, converter));

        // 3. LocalDateTime → its LocalTime part
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 9, 15, 20);
        assertEquals(ldt.toLocalTime(), LocalDateTimeConversions.toLocalTime(ldt, converter));

        // 4. LocalDate → midnight (00:00)
        LocalDate ld = LocalDate.of(2023, 5, 10);
        assertEquals(LocalTime.MIDNIGHT, LocalDateTimeConversions.toLocalTime(ld, converter));

        // 5. OffsetTime → its LocalTime part
        OffsetTime ot = OffsetTime.of(11, 22, 33, 0, ZoneOffset.ofHours(-5));
        assertEquals(ot.toLocalTime(), LocalDateTimeConversions.toLocalTime(ot, converter));

        // 6. OffsetDateTime → its LocalTime part
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 14, 30, 0, 0, ZoneOffset.ofHours(2));
        assertEquals(odt.toLocalTime(), LocalDateTimeConversions.toLocalTime(odt, converter));

        // 7. java.util.Date → LocalTime using the system default zone
        long epochMilli = 1_600_000_000_000L; // a fixed instant
        Date date = new Date(epochMilli);
        LocalTime expectedFromDate = date.toInstant()
                                         .atZone(ZoneId.systemDefault())
                                         .toLocalTime();
        assertEquals(expectedFromDate, LocalDateTimeConversions.toLocalTime(date, converter));

        // 8. java.sql.Time → its built‑in toLocalTime()
        Time sqlTime = new Time(epochMilli);
        assertEquals(sqlTime.toLocalTime(), LocalDateTimeConversions.toLocalTime(sqlTime, converter));

        // 9. java.sql.Timestamp → LocalDateTime → LocalTime
        Timestamp ts = new Timestamp(epochMilli);
        assertEquals(ts.toLocalDateTime().toLocalTime(),
                     LocalDateTimeConversions.toLocalTime(ts, converter));
    }
}
