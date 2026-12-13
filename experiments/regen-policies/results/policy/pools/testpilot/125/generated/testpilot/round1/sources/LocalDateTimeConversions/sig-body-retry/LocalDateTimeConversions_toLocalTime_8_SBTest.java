package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link LocalDateTimeConversions#toLocalTime(Object, Converter)}.
 * <p>
 * The original test passed {@code null} as the {@link Converter} argument which caused a
 * {@code NullPointerException} because {@code LocalDateTimeConversions} accesses
 * {@code converter.getOptions()}.  The fix creates a minimal mock {@code Converter}
 * that returns a non‑null {@link Options} instance.  All other methods of the mock are
 * irrelevant for the behaviour exercised by this test.
 */
public class LocalDateTimeConversions_toLocalTime_8_SBTest {

    /** A dummy {@link Converter} that supplies a non‑null {@link Options} object. */
    private static final Converter DUMMY_CONVERTER = createDummyConverter();

    private static Converter createDummyConverter() {
        Converter mock = Mockito.mock(Converter.class);
        // The conversion code only needs a non‑null Options instance.
        Mockito.when(mock.getOptions()).thenReturn(new Options());
        return mock;
    }

    @Test
    public void testToLocalTime() {
        // 1. LocalDateTime input – should return its own LocalTime
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 13, 45, 30, 123_456_789);
        assertEquals(ldt.toLocalTime(),
                LocalDateTimeConversions.toLocalTime(ldt, DUMMY_CONVERTER));

        // 2. ZonedDateTime input – should return the same LocalTime irrespective of zone
        ZonedDateTime zdtUtc = ZonedDateTime.of(ldt, ZoneId.of("UTC"));
        assertEquals(ldt.toLocalTime(),
                LocalDateTimeConversions.toLocalTime(zdtUtc, DUMMY_CONVERTER));

        // 3. java.util.Date input – conversion uses the system default zone
        Date date = Date.from(zdtUtc.toInstant());
        LocalTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(),
                ZoneId.systemDefault()).toLocalTime();
        assertEquals(expectedFromDate,
                LocalDateTimeConversions.toLocalTime(date, DUMMY_CONVERTER));

        // 4. String input in ISO‑8601 format – should be parsed correctly
        String isoString = "2023-05-15T13:45:30";
        assertEquals(LocalTime.of(13, 45, 30),
                LocalDateTimeConversions.toLocalTime(isoString, DUMMY_CONVERTER));

        // 5. java.sql.Timestamp input – behaves like java.util.Date
        java.sql.Timestamp ts = java.sql.Timestamp.valueOf(ldt);
        LocalTime expectedFromTs = LocalDateTime.ofInstant(ts.toInstant(),
                ZoneId.systemDefault()).toLocalTime();
        assertEquals(expectedFromTs,
                LocalDateTimeConversions.toLocalTime(ts, DUMMY_CONVERTER));
    }
}
