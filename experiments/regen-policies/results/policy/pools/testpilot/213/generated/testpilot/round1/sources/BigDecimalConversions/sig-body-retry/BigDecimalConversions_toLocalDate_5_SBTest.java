package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Fixed test for {@link BigDecimalConversions#toLocalDate(BigDecimal, java.time.ZoneId)}.
 * The original test passed {@code null} as the second argument, which caused a
 * {@code NullPointerException} inside the conversion method because the method
 * expects a non‑null {@code ZoneId} (it uses the zone to convert epoch
 * milliseconds to a {@code LocalDate}).  Supplying {@code ZoneOffset.UTC}
 * resolves the issue and makes the test pass.
 */
public class BigDecimalConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // 1. Null input should return null (zone can be any non‑null value)
        assertNull("Null source should produce null LocalDate",
                BigDecimalConversions.toLocalDate(null, ZoneOffset.UTC));

        // 2. Zero (epoch) should map to 1970‑01‑01
        BigDecimal epoch = BigDecimal.ZERO;
        LocalDate epochDate = BigDecimalConversions.toLocalDate(epoch, ZoneOffset.UTC);
        assertEquals("Epoch should be 1970-01-01",
                LocalDate.of(1970, 1, 1), epochDate);

        // 3. A known epoch‑millisecond value (2021‑01‑01T00:00:00Z) should map to 2021‑01‑01
        BigDecimal millis20210101 = new BigDecimal("1609459200000"); // 2021‑01‑01 00:00:00 UTC
        LocalDate date20210101 = BigDecimalConversions.toLocalDate(millis20210101, ZoneOffset.UTC);
        assertEquals("1609459200000 ms should be 2021-01-01",
                LocalDate.of(2021, 1, 1), date20210101);
    }
}
