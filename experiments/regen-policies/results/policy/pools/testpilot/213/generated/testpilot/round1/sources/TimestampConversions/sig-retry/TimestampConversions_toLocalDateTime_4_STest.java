package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link TimestampConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@link Converter} argument, which caused a
 * {@link NullPointerException} because the implementation accesses {@code converter.getOptions()}
 * without a null‑check.  The fix supplies a real {@link Converter} instance for the normal
 * conversion paths and continues to use a Mockito mock only for the custom conversion
 * verification.
 */
public class TimestampConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // a real Converter instance – it provides a non‑null options map required by the implementation
        Converter realConverter = new Converter();

        // 1. java.sql.Timestamp
        Timestamp ts = Timestamp.valueOf("2023-01-02 12:34:56.123456789");
        LocalDateTime ldtFromTs = TimestampConversions.toLocalDateTime(ts, realConverter);
        assertEquals(ts.toLocalDateTime(), ldtFromTs);

        // 2. java.util.Date (millisecond precision)
        Date date = new Date(ts.getTime());
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals(expectedFromDate, TimestampConversions.toLocalDateTime(date, realConverter));

        // 3. java.time.Instant
        Instant instant = ts.toInstant();
        LocalDateTime expectedFromInstant = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        assertEquals(expectedFromInstant, TimestampConversions.toLocalDateTime(instant, realConverter));

        // 4. java.time.LocalDate (should become start‑of‑day)
        LocalDate localDate = LocalDate.of(2023, 1, 2);
        LocalDateTime expectedFromLocalDate = localDate.atStartOfDay();
        assertEquals(expectedFromLocalDate, TimestampConversions.toLocalDateTime(localDate, realConverter));

        // 5. java.time.LocalDateTime (identity)
        LocalDateTime originalLdt = LocalDateTime.of(2023, 1, 2, 12, 34, 56, 123456789);
        assertEquals(originalLdt, TimestampConversions.toLocalDateTime(originalLdt, realConverter));

        // 6. Custom conversion via a supplied Converter (Mockito mock)
        Converter mockConverter = Mockito.mock(Converter.class);
        String customInput = "custom";
        LocalDateTime customResult = LocalDateTime.of(2000, 1, 1, 0, 0);
        Mockito.when(mockConverter.convert(customInput, LocalDateTime.class)).thenReturn(customResult);
        // The mock does not need to provide options for this call because the method will
        // delegate to the mock's convert() before touching options.
        LocalDateTime fromCustom = TimestampConversions.toLocalDateTime(customInput, mockConverter);
        assertEquals(customResult, fromCustom);
        Mockito.verify(mockConverter).convert(customInput, LocalDateTime.class);
    }
}
