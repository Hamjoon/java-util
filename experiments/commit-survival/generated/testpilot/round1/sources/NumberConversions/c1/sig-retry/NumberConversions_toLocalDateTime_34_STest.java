package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLocalDateTime(Object, Converter)}.
 */
public class NumberConversions_toLocalDateTime_34_STest {

    @Test
    public void testToLocalDateTime() {
        // 1. Direct LocalDateTime instance should be returned unchanged.
        //    The method tries to cast the source to Number before checking its type,
        //    so we must supply a Converter that knows how to handle a LocalDateTime.
        LocalDateTime now = LocalDateTime.now().withNano(0);
        Converter mockConverterForLdt = Mockito.mock(Converter.class);
        Mockito.when(mockConverterForLdt.convert(now, LocalDateTime.class)).thenReturn(now);
        assertEquals("LocalDateTime should be returned as‑is via Converter",
                now,
                NumberConversions.toLocalDateTime(now, mockConverterForLdt));

        // 2. java.util.Date should be converted using the system default zone.
        long epochMilli = 1609459200123L; // 2021‑01‑01T00:00:00.123Z
        Date date = new Date(epochMilli);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());
        assertEquals("Date should be converted to LocalDateTime",
                expectedFromDate,
                NumberConversions.toLocalDateTime(date, null));

        // 3. ISO‑8601 string should be parsed.
        String isoString = "2022-12-31T23:59:59";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        assertEquals("String should be parsed to LocalDateTime",
                expectedFromString,
                NumberConversions.toLocalDateTime(isoString, null));

        // 4. Long representing epoch milliseconds should be converted.
        Long epochMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        LocalDateTime expectedFromLong = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
        assertEquals("Long epoch millis should be converted to LocalDateTime",
                expectedFromLong,
                NumberConversions.toLocalDateTime(epochMillis, null));

        // 5. When an unsupported type is supplied, the provided Converter is consulted.
        //    Here we mock a Converter that returns null for any conversion attempt.
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
               .thenReturn(null);
        assertNull("Unsupported type should result in null when Converter returns null",
                NumberConversions.toLocalDateTime(unknown, mockConverter));
    }
}
