package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // 1. Epoch start – should be converted to BigInteger.ZERO
        OffsetDateTime epoch = OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        BigInteger resultEpoch = OffsetDateTimeConversions.toBigInteger(epoch, null);
        assertEquals("Epoch OffsetDateTime should convert to 0", BigInteger.ZERO, resultEpoch);

        // 2. A known date‑time with a positive offset.
        //    2020‑01‑01T12:34:56+02:00  →  Instant = 2020‑01‑01T10:34:56Z
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2));

        // OffsetDateTimeConversions.toBigInteger returns the number of nanoseconds since the epoch.
        long epochSeconds = odt.toInstant().getEpochSecond();               // seconds since epoch
        BigInteger expected = BigInteger.valueOf(epochSeconds)
                                          .multiply(BigInteger.valueOf(1_000_000_000L)); // nanoseconds

        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, null);
        assertEquals("Conversion should match the epoch‑nanosecond value", expected, actual);

        // 3. Verify that a null source returns null (the implementation guards against NPE)
        assertNull("Null source should return null", OffsetDateTimeConversions.toBigInteger(null, null));

        // 4. Verify that an unsupported type returns null (the method is expected to be type‑safe)
        assertNull("Unsupported type should return null", OffsetDateTimeConversions.toBigInteger("not an OffsetDateTime", null));
    }
}
