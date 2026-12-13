package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.math.BigInteger;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link BigIntegerConversions#toLocalDate(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDate_9_STest {

    @Test
    public void testToLocalDate() {
        // Ensure a deterministic time‑zone for the conversion (UTC)
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // Mock Converter and its options so that getZoneId() returns UTC.
            Converter converter = Mockito.mock(Converter.class);
            ConverterOptions options = Mockito.mock(ConverterOptions.class);
            Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
            Mockito.when(converter.getOptions()).thenReturn(options);

            // 0 days since the epoch → 1970‑01‑01
            LocalDate dateZero = BigIntegerConversions.toLocalDate(BigInteger.ZERO, converter);
            assertEquals(LocalDate.ofEpochDay(0), dateZero);

            // 1 day since the epoch → 1970‑01‑02
            LocalDate dateOne = BigIntegerConversions.toLocalDate(BigInteger.ONE, converter);
            assertEquals(LocalDate.ofEpochDay(1), dateOne);

            // -1 day (the day before the epoch) → 1969‑12‑31
            LocalDate dateMinusOne = BigIntegerConversions.toLocalDate(BigInteger.valueOf(-1), converter);
            assertEquals(LocalDate.ofEpochDay(-1), dateMinusOne);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
