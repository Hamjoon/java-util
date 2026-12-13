package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.*;
import java.util.Date;
import java.util.TimeZone;

/**
 * Fixed test for {@link DateConversions#toLocalDate(Object, Converter)}.
 *
 * The original test passed a {@code LocalDateTime} directly to the method, which caused a
 * {@code ClassCastException} because the implementation only knows how to handle {@code java.util.Date}
 * (and related types).  The test now converts the {@code LocalDateTime} to a {@code Date} using the
 * UTC time‑zone, matching the expectations of the conversion method.
 */
public class DateConversions_toLocalDate_12_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange
        // The conversion method does not actually use the Converter for the types we test,
        // but the signature requires one.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Preserve the original default time‑zone and force UTC for deterministic results.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // -----------------------------------------------------------------
            // 1) Convert from a LocalDateTime (via java.util.Date)
            // -----------------------------------------------------------------
            LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 17, 15, 30, 45);
            // Convert the LocalDateTime to a Date using UTC.
            Date dateFromLdt = Date.from(ldt.atZone(ZoneId.of("UTC")).toInstant());

            LocalDate expectedFromLdt = LocalDate.of(2023, Month.MAY, 17);
            LocalDate resultFromLdt = DateConversions.toLocalDate(dateFromLdt, mockConverter);
            assertEquals("LocalDate should be extracted from LocalDateTime (via Date)",
                         expectedFromLdt, resultFromLdt);

            // -----------------------------------------------------------------
            // 2) Convert directly from a java.util.Date
            // -----------------------------------------------------------------
            Instant instant = Instant.parse("2023-05-17T15:30:45Z");
            Date date = Date.from(instant);
            LocalDate expectedFromDate = LocalDate.of(2023, Month.MAY, 17);
            LocalDate resultFromDate = DateConversions.toLocalDate(date, mockConverter);
            assertEquals("LocalDate should be derived from java.util.Date in UTC",
                         expectedFromDate, resultFromDate);
        } finally {
            // Restore the original default time‑zone to avoid side effects on other tests.
            TimeZone.setDefault(originalZone);
        }
    }
}
