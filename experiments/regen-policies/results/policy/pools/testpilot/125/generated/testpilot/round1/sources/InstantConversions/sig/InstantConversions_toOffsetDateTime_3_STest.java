package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;

public class InstantConversions_toOffsetDateTime_3_STest {

    @Test
    public void testToOffsetDateTime() {
        // ------------------------------------------------------------
        // 1‑4: Known source types – the supplied Converter must NOT be used.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Instant
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        OffsetDateTime fromInstant = InstantConversions.toOffsetDateTime(instant, mockConverter);
        assertEquals(OffsetDateTime.ofInstant(instant, ZoneOffset.UTC), fromInstant);

        // 2. java.util.Date
        Date date = Date.from(instant);
        OffsetDateTime fromDate = InstantConversions.toOffsetDateTime(date, mockConverter);
        assertEquals(OffsetDateTime.ofInstant(instant, ZoneOffset.UTC), fromDate);

        // 3. Long epoch‑millis
        Long epochMilli = instant.toEpochMilli();
        OffsetDateTime fromLong = InstantConversions.toOffsetDateTime(epochMilli, mockConverter);
        assertEquals(OffsetDateTime.ofInstant(instant, ZoneOffset.UTC), fromLong);

        // 4. OffsetDateTime (should be returned unchanged)
        OffsetDateTime original = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));
        OffsetDateTime fromOdt = InstantConversions.toOffsetDateTime(original, mockConverter);
        assertSame("OffsetDateTime instance should be returned unchanged", original, fromOdt);

        // Verify that the mock converter was never invoked for the supported types.
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 5: Unknown source type – the method must delegate to the Converter.
        // ------------------------------------------------------------
        Object unknown = new Object();
        OffsetDateTime fallback = OffsetDateTime.now();

        Converter fallbackConverter = Mockito.mock(Converter.class);
        Mockito.when(fallbackConverter.convert(unknown, OffsetDateTime.class)).thenReturn(fallback);

        OffsetDateTime result = InstantConversions.toOffsetDateTime(unknown, fallbackConverter);
        assertSame("Converter should supply the result for unknown types", fallback, result);
        Mockito.verify(fallbackConverter, Mockito.times(1))
               .convert(unknown, OffsetDateTime.class);
    }
}
