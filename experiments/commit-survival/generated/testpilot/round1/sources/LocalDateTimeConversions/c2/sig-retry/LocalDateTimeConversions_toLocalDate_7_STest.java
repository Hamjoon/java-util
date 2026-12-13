package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDate_7_STest {

    @Test
    public void testToLocalDate() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1. LocalDate – the current implementation casts to LocalDateTime, so a
            //    ClassCastException is expected.
            LocalDate localDate = LocalDate.of(2022, 5, 15);
            assertThrows(ClassCastException.class,
                    () -> LocalDateTimeConversions.toLocalDate(localDate, null));

            // 2. LocalDateTime – should be converted to its date component
            LocalDateTime ldt = LocalDateTime.of(2022, 5, 15, 13, 45, 30);
            assertEquals(localDate, LocalDateTimeConversions.toLocalDate(ldt, null));

            // 3. java.util.Date – conversion uses the system default zone (forced to UTC above)
            Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            assertEquals(localDate, LocalDateTimeConversions.toLocalDate(date, null));

            // 4. String – conversion is delegated to the supplied Converter
            Converter mockConverter = Mockito.mock(Converter.class);
            Mockito.when(mockConverter.convert("2022-05-15", LocalDate.class)).thenReturn(localDate);

            assertEquals(localDate, LocalDateTimeConversions.toLocalDate("2022-05-15", mockConverter));

            // Verify that the mock was invoked exactly once with the expected arguments
            Mockito.verify(mockConverter).convert("2022-05-15", LocalDate.class);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
