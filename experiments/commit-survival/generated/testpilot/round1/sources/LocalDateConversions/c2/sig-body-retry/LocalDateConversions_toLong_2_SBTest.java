package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 *
 * The {@code LocalDateConversions} class only knows how to convert the
 * Java‑time types it is responsible for.  It does **not** handle {@code java.util.Date}
 * (that conversion lives in a different conversion class).  Therefore this test
 * exercises the supported types only and verifies that the supplied {@link Converter}
 * is never consulted.
 */
public class LocalDateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter that should never be invoked for the types we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1. java.time.Instant
        // -----------------------------------------------------------------
        long epochMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z
        Instant instant = Instant.ofEpochMilli(epochMillis);
        long resultFromInstant = LocalDateConversions.toLong(instant, mockConverter);
        assertEquals("Instant should be converted to its epoch milli value",
                     epochMillis, resultFromInstant);

        // -----------------------------------------------------------------
        // 2. java.time.LocalDateTime (interpreted as UTC)
        // -----------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2021, Month.JANUARY, 1, 0, 0, 0);
        long expectedFromLdt = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        long resultFromLdt = LocalDateConversions.toLong(ldt, mockConverter);
        assertEquals("LocalDateTime should be interpreted as UTC and converted correctly",
                     expectedFromLdt, resultFromLdt);

        // -----------------------------------------------------------------
        // 3. java.time.LocalDate (treated as start of day UTC)
        // -----------------------------------------------------------------
        LocalDate ld = LocalDate.of(2021, Month.JANUARY, 1);
        long expectedFromLd = ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long resultFromLd = LocalDateConversions.toLong(ld, mockConverter);
        assertEquals("LocalDate should be interpreted as start of day UTC and converted correctly",
                     expectedFromLd, resultFromLd);

        // Verify that the mock converter was never used – the conversion should be
        // performed directly by LocalDateConversions.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
