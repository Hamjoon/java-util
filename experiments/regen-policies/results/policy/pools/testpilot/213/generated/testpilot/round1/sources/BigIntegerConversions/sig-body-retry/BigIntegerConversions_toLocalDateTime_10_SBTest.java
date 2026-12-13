package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class BigIntegerConversions_toLocalDateTime_10_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Preserve the original default time‑zone so we can restore it after the test
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            // Force the JVM to use UTC – this makes the expected result deterministic
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            ZoneId utc = ZoneId.of("UTC");

            // -----------------------------------------------------------------
            // 1️⃣  Epoch‑millisecond 0 → 1970‑01‑01T00:00:00 (UTC)
            // -----------------------------------------------------------------
            BigInteger epochZero = BigInteger.valueOf(0L);
            // Mock a Converter that returns a non‑null ConverterOptions with UTC zone
            Converter dummyConverter = Mockito.mock(Converter.class);
            ConverterOptions dummyOptions = Mockito.mock(ConverterOptions.class);
            Mockito.when(dummyConverter.getOptions()).thenReturn(dummyOptions);
            Mockito.when(dummyOptions.getZoneId()).thenReturn(utc);

            LocalDateTime resultZero = BigIntegerConversions.toLocalDateTime(epochZero, dummyConverter);
            assertEquals(LocalDateTime.of(1970, 1, 1, 0, 0, 0), resultZero);

            // -----------------------------------------------------------------
            // 2️⃣  A known epoch‑millisecond value
            //     1_600_000_000_000L corresponds to 2020‑09‑13T12:26:40 (UTC)
            // -----------------------------------------------------------------
            long epochMillis = 1_600_000_000_000L;
            BigInteger epochBig = BigInteger.valueOf(epochMillis);
            LocalDateTime expected = LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(epochMillis), utc);
            LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epochBig, dummyConverter);
            assertEquals(expected, actual);
        } finally {
            // Restore the original default time‑zone to avoid side‑effects on other tests
            TimeZone.setDefault(originalTZ);
        }
    }
}
