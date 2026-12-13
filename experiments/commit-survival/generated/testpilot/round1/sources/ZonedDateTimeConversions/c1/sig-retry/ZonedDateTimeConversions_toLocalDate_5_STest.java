package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toLocalDate_5_STest {

    /**
     * Minimal stub implementation of {@link Converter} that satisfies the
     * {@code getOptions()} call used inside {@code ZonedDateTimeConversions}.
     * All other behaviour of {@code Converter} is irrelevant for these tests,
     * therefore the stub simply returns an empty, immutable map.
     */
    private static final Converter STUB_CONVERTER = new Converter() {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }
    };

    @Test
    public void testToLocalDate() {
        // 1. Convert from a ZonedDateTime – the date part should be extracted.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 15, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expected = LocalDate.of(2023, 5, 17);
        LocalDate result = ZonedDateTimeConversions.toLocalDate(zdt, STUB_CONVERTER);
        assertEquals("ZonedDateTime conversion failed", expected, result);

        // 2. Convert from a java.util.Date – should yield the same LocalDate.
        Date date = Date.from(zdt.toInstant());
        result = ZonedDateTimeConversions.toLocalDate(date, STUB_CONVERTER);
        assertEquals("Date conversion failed", expected, result);

        // 3. Convert from an ISO‑8601 date string.
        String isoDate = "2023-05-17";
        result = ZonedDateTimeConversions.toLocalDate(isoDate, STUB_CONVERTER);
        assertEquals("ISO date string conversion failed", expected, result);

        // 4. Convert from an ISO‑8601 date‑time string – only the date part is kept.
        String isoDateTime = "2023-05-17T10:20:30Z";
        result = ZonedDateTimeConversions.toLocalDate(isoDateTime, STUB_CONVERTER);
        assertEquals("ISO date‑time string conversion failed", expected, result);

        // 5. Null input should return null (graceful handling).
        assertNull("Null input should produce null",
                ZonedDateTimeConversions.toLocalDate(null, STUB_CONVERTER));
    }
}
