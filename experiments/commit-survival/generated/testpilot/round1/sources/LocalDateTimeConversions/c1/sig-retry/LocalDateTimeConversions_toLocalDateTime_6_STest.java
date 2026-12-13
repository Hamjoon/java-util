package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // Prepare a non‑null Converter mock – the implementation under test
        // calls converter.getOptions() even for the supported types.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // -----------------------------------------------------------------
        // 1. Pass a LocalDateTime – should be returned unchanged.
        // -----------------------------------------------------------------
        LocalDateTime now = LocalDateTime.now().withNano(0); // strip nanos for deterministic comparison
        assertSame("When a LocalDateTime is supplied it should be returned unchanged",
                now,
                LocalDateTimeConversions.toLocalDateTime(now, mockConverter));

        // -----------------------------------------------------------------
        // 2. Pass a java.util.Date – should be converted using the system default zone.
        // -----------------------------------------------------------------
        Date date = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime fromDate = LocalDateTimeConversions.toLocalDateTime(date, mockConverter);
        assertEquals("Date should be converted to the same LocalDateTime (system default zone)",
                now, fromDate);

        // -----------------------------------------------------------------
        // 3. Pass an ISO‑8601 String – should be parsed to a LocalDateTime.
        // -----------------------------------------------------------------
        String isoString = now.toString(); // e.g. "2023-08-15T13:45:30"
        LocalDateTime fromString = LocalDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertEquals("ISO‑8601 string should be parsed to the same LocalDateTime",
                now, fromString);

        // -----------------------------------------------------------------
        // 4. Pass an unsupported type – the method must delegate to the supplied Converter.
        // -----------------------------------------------------------------
        Object unknown = new Object();
        LocalDateTime expected = LocalDateTime.of(2000, 1, 1, 12, 0);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(LocalDateTime.class)))
               .thenReturn(expected);

        LocalDateTime delegated = LocalDateTimeConversions.toLocalDateTime(unknown, mockConverter);
        assertEquals("When the value cannot be handled directly, the Converter should be used",
                expected, delegated);
        Mockito.verify(mockConverter).convert(unknown, LocalDateTime.class);
    }
}
