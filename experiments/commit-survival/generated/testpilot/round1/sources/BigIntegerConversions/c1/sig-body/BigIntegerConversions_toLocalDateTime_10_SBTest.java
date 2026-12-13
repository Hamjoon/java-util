package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class BigIntegerConversions_toLocalDateTime_10_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // A mock Converter – the method under test does not use it for the
            // numeric path, but we provide it to satisfy the signature.
            Converter mockConverter = Mockito.mock(Converter.class);

            // 1️⃣  Epoch 0 → 1970‑01‑01T00:00:00
            LocalDateTime zeroResult = BigIntegerConversions.toLocalDateTime(BigInteger.ZERO, mockConverter);
            assertEquals(LocalDateTime.of(1970, 1, 1, 0, 0, 0), zeroResult);

            // 2️⃣  A known epoch second (1 600 000 000) → 2020‑09‑13T12:26:40
            long epochSeconds = 1_600_000_000L;
            LocalDateTime expected = LocalDateTime.of(2020, 9, 13, 12, 26, 40);
            LocalDateTime actual = BigIntegerConversions.toLocalDateTime(BigInteger.valueOf(epochSeconds), mockConverter);
            assertEquals(expected, actual);
        } finally {
            // Restore the original default time‑zone to avoid side‑effects on other tests
            TimeZone.setDefault(original);
        }
    }
}
